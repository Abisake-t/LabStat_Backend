package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.features.comparator.quote.QuoteFile;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.envers.Audited;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static io.micrometer.common.util.StringUtils.isNotEmpty;
import static org.apache.commons.lang3.StringUtils.defaultString;

@Entity
@Table(name = Quote.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class Quote extends BaseEntity {
    public static final String TABLE_NAME = "quote";

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    @ManyToOne
    @JoinColumn(name = "carrier_id")
    private Carrier carrier;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Boolean analysisComplete;

    @OneToMany(mappedBy = "quote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<EmployeeClassQuote> employeeClassQuotes = new ArrayList<>();

    @OneToMany(mappedBy = "quote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<QuoteDocument> documents = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String exceptionDetails;

    private Instant inferenceStartTs;
    private Instant inferenceCompleteTs;
    private Instant ocrStartTs;
    private Instant ocrCompleteTs;

    @Enumerated(EnumType.STRING)
    private Type quoteType;

    public void addDocuments(List<QuoteDocument> documents) {
        documents.forEach(this::addDocument);
    }

    public void addDocument(QuoteDocument document) {
        if (documents == null) {
            documents = new ArrayList<>();
        }
        documents.add(document);
        document.setQuote(this);
    }

    public enum Status {
        ACCEPTED,
        DOCUMENT_ADDED,
        OCR_STARTED,
        OCR_COMPLETE,
        OCR_FAILED,
        ANALYSIS_STARTED,
        ANALYSIS_COMPLETE,
        ANALYSIS_FAILED,
        INFERENCE_STARTED,
        INFERENCE_COMPLETE,
        INFERENCE_FAILED,
        TIMED_OUT
    }

    public enum Type {
        NEW,
        RENEWAL,
        CURRENT
    }

/**
 * Get OCR text for a specific class, or the entire quote if there is no class specific documents
 * @param className The class name, or null for the entire quote
 * @return The OCR text for the specified class or the entire quote if there is no class specific documents
 */
    public String getOcrText(String className) {
        List<QuoteDocument> classDocuments = documents.stream()
                .filter(doc -> className.equals(doc.getClassName()))
                .toList();

        return classDocuments.isEmpty() ? getOcrText() : getOcrText(classDocuments);
    }

    /**
     * Get OCR text for the quote. Includes all quote documents appended together
     * separated by a header block
     * @return The OCR text for the specified documents
     */
    public String getOcrText() {
        return getOcrText(documents);
    }

    /**
     * Get OCR text for a list of documents. Includes all documents appended together
     * separated by a header block
     * @param documents The documents to get the OCR text for
     * @return The OCR text for the specified documents
     */
    public static String getOcrText(List<QuoteDocument> documents) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < documents.size(); i++) {
            var doc = documents.get(i);

            // Insert the header block before each document's text
            result.append("\n----------------------\n")
                    .append("Start of document ").append(i + 1).append("\n")
                    .append("Filename - ").append(defaultString(doc.getOriginalFileName())).append("\n")
                    .append("----------------------\n");

            // Append OCR text
            result.append(doc.getOcrText());
        }

        return result.toString();
    }


    private static final Set<Status> COMPLETED_STATUSES = EnumSet.of(
            Status.INFERENCE_COMPLETE,
            Status.INFERENCE_FAILED,
            Status.OCR_FAILED,
            Status.TIMED_OUT,
            Status.ANALYSIS_FAILED
    );

    private static final Set<Status> INCOMPLETE_STATUSES = EnumSet.of(
            Status.ACCEPTED,
            Status.DOCUMENT_ADDED,
            Status.OCR_COMPLETE,
            Status.OCR_STARTED,
            Status.INFERENCE_STARTED,
            Status.ANALYSIS_STARTED,
            Status.ANALYSIS_COMPLETE
    );

    public boolean isComplete() {
        return COMPLETED_STATUSES.contains(status);
    }

    public boolean isIncomplete() {
        return INCOMPLETE_STATUSES.contains(status);
    }

    public boolean isTimedOut(Duration duration) {
        return isIncomplete() && !getLastModifiedDate().isAfter(Instant.now().minus(duration));
    }

    public void setTimedOut() {
        this.status = Status.TIMED_OUT;
    }

    public boolean isAllQuoteDocumentsOcrComplete() {
        return documents.stream().allMatch(doc -> doc.isOcrComplete() || doc.isOcrFailed());
    }

    public boolean anyDocumentOcrFailed() {
        return documents.stream().anyMatch(doc -> doc.isOcrFailed());
    }

    public List<String> getOcrExceptions() {
        return documents == null ? new ArrayList<>() :
        documents.stream()
                .filter(doc -> doc.getOcr() != null)
                .map(doc -> doc.getOcr().getExceptionDetails())
                .filter(StringUtils::isNotEmpty).toList();
    }

    public List<String> getEmployeeClassQuoteExceptions() {
        List<String> exceptions = new ArrayList<>();
        for (EmployeeClassQuote ecq : employeeClassQuotes) {
            if (ecq != null && isNotEmpty(ecq.getExceptionDetails())) {
                exceptions.add(ecq.getExceptionDetails());
            }
        }
        return exceptions;
    }

    public List<String> getQuoteExceptions() {
        List<String> exceptions = new ArrayList<>();
        if (isNotEmpty(exceptionDetails)) {
            exceptions.add(exceptionDetails);
        }
        exceptions.addAll(getOcrExceptions());
        exceptions.addAll(getEmployeeClassQuoteExceptions());
        return exceptions;
    }

    public boolean isAnalysisComplete() {
        return analysisComplete != null && analysisComplete;
    }

    public void addEmployeeClassQuote(EmployeeClassQuote employeeClassQuote) {
        if (employeeClassQuotes == null) {
            employeeClassQuotes = new ArrayList<>();
        }
        employeeClassQuotes.add(employeeClassQuote);
        employeeClassQuote.setQuote(this);
    }

    public void addNewDocuments(List<QuoteFile> files) {
        List<QuoteDocument> docs = files.stream()
                .map(QuoteDocument::new)
                .toList();
        this.addDocuments(docs);
        this.setStatus(Quote.Status.DOCUMENT_ADDED);
    }

    public boolean anyEmployeeClassQuotesFailed() {
        return employeeClassQuotes.stream().anyMatch(EmployeeClassQuote::isFailed);
    }

    public Set<Prompt.Type> promptTypes() {
        return carrier.getPrompts().stream().map(Prompt::getType).collect(Collectors.toSet());
    }

    public boolean hasPrompt(Prompt.Type type) {
        return promptTypes().contains(type);
    }

    public Prompt getPromptByType(Prompt.Type type) {
        return carrier.getPrompts().stream().filter(p -> p.getType().equals(type)).findFirst().orElse(null);
    }
}
