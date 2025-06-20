package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getMap;

@Entity
@Table(name = Plan.TABLE_NAME)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Plan extends BaseEntity {
    public static final String TABLE_NAME = "plan";

    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String friendly;

    private Integer rtqNumber;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> rtq;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Object> alternateFields;

    @ManyToOne
    @JoinColumn(name = "proposal_id", nullable = false)
    private Proposal proposal;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Quote> quotes;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<EmployeeClass> employeeClasses;

    @Transient
    private Status status;

    private Boolean extractRtqFromQuote;
    private Boolean detailsConfirmed;
    private Boolean backendRtqExtraction;

    public enum QuoteSortOrder {
        ALPHABETIC, LOWEST_PRICE, HIGHEST_PRICE, CUSTOM;
    }

    public Status getStatus() {
        if (allQuotesComplete()) {
            return Status.COMPLETE;
        }

        return Status.IN_PROGRESS;
    }

    public List<Quote> getTimedOutQuotes(Duration duration) {
        return quotes.stream().filter(quote -> quote.isTimedOut(duration)).toList();
    }

    public List<Quote> completeQuotes() {
        return quotes.stream()
                .filter(Quote::isComplete)
                .toList();
    }

    public void addAllQuotes(List<Quote> quotes) {
        quotes.forEach(quote -> quote.setPlan(this));
        if (this.quotes == null) {
            this.quotes = quotes;
            return;
        }
        this.quotes.addAll(quotes);
    }

    public void addQuote(Quote quote) {
        quote.setPlan(this);
        if (this.quotes == null) {
            this.quotes = List.of(quote);
            return;
        }
        this.quotes.add(quote);
    }

    public void removeQuote(Quote quote) {
        if (this.quotes == null) {
            return;
        }
        quote.setPlan(null);
        this.quotes.remove(quote);
    }

    public boolean allQuotesComplete() {
        return quotes == null || quotes.stream().allMatch(Quote::isComplete);
    }

    public boolean isComplete() {
        return allQuotesComplete();
    }

    public void timeOutQuotes(Duration duration) {
        getTimedOutQuotes(duration).stream().forEach(Quote::setTimedOut);
    }

    public enum Status {
        IN_PROGRESS, COMPLETE;
    }

    public void setRtqFromObject(Object details) {
        this.rtq = getMap(details);
    }

    public boolean isMain() {
        return (rtqNumber == null || rtqNumber == 1);
    }

    public boolean isAlternate() {
        return !isMain();
    }

    public void addClass(EmployeeClass employeeClass) {
        if (this.employeeClasses == null) {
            this.employeeClasses = new ArrayList<>();
        }

        employeeClass.setPlan(this);
        this.employeeClasses.add(employeeClass);
    }

    public void addClasses(Collection<EmployeeClass> employeeClasses) {
        if (this.employeeClasses == null) {
            this.employeeClasses = new ArrayList<>();
        }

        for (var employeeClass : employeeClasses) {
            employeeClass.setPlan(this);
            this.employeeClasses.add(employeeClass);
        }
    }

    public List<String> getCarriers() {
        return quotes.stream().map(q -> q.getCarrier().getName()).toList();
    }

    public boolean hasCarrier(String carrier) {
        return getCarriers().contains(carrier);
    }

    public Optional<Quote> getQuoteByCarrier(String carrier) {
        return quotes.stream()
                .filter(q -> q.getCarrier().getName().equals(carrier)).findFirst();
    }

    public Optional<Quote> getQuoteByUUID(UUID uuid) {
        return quotes.stream()
                .filter(q -> q.getUuid().equals(uuid)).findFirst();
    }

    public List<Quote> filterQuotesByStatus(Quote.Status status) {
        return quotes.stream().filter(q -> q.getStatus() == status).toList();
    }

    public Set<UUID> getQuoteDocumentUuids() {
        return quotes.stream()
                .flatMap(q -> q.getDocuments().stream())
                .map(QuoteDocument::getDocumentStorageUuid)
                .collect(Collectors.toSet());
    }

    public Set<UUID> getAllDocumentUuids() {
        Set<UUID> allUuids = getQuoteDocumentUuids();
        UUID rtqUuid = proposal.getRtqFileUuid();
        if (rtqUuid != null) {
            allUuids.add(rtqUuid);
        }
        return allUuids;
    }

    public String getZipName() {
        return String.format("%s-%s.zip", proposal.getCustomer().getName() + proposal.getId(), name);
    }
}
