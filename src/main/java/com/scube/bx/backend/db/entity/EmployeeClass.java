package com.scube.bx.backend.db.entity;

import com.scube.bx.backend.db.converter.HashMapToJsonConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.envers.Audited;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.scube.bx.backend.features.comparator.plan.PlanService.getDiff;
import static com.scube.bx.backend.features.comparator.util.ComparatorUtil.getMap;

@Entity
@Table(name = EmployeeClass.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Audited
public class EmployeeClass extends BaseEntity {
    public static final String TABLE_NAME = "employee_class";

    @Column(nullable = false)
    @Size(max = 255)
    private String name;

    @Column(nullable = false)
    @Size(max = 255)
    private String friendly;

    @Column(nullable = false)
    private Integer displayOrder;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Serializable> rtq;

    @Convert(converter = HashMapToJsonConverter.class)
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private Map<String, Object> classFields;

    @ManyToOne
    @JoinColumn(name = "plan_id")
    private Plan plan;

    private Boolean rtqSetFlag;

    @OneToMany(mappedBy = "employeeClass", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<EmployeeClassQuote> employeeClassQuotes = new ArrayList<>();

    public void setRtqFromObject(Object details) {
        this.rtq = getMap(details);
    }

    public void addEmployeeClassQuote(EmployeeClassQuote employeeClassQuote) {
        if (employeeClassQuotes == null) {
            employeeClassQuotes = new ArrayList<>();
        }
        employeeClassQuotes.add(employeeClassQuote);
        employeeClassQuote.setEmployeeClass(this);
    }

    public Map<String, Object> calculateClassDifferences() {
        return calculateClassDifferences(this, plan.getEmployeeClasses());
    }

    public Map<String, Object> calculateClassDifferences(List<EmployeeClass> employeeClasses) {
        return calculateClassDifferences(this, employeeClasses);
    }

    public static Map<String, Object> calculateClassDifferences(EmployeeClass ec, List<EmployeeClass> employeeClasses) {
        return employeeClasses.stream()
                .filter(otherClass -> !otherClass.equals(ec)) // Exclude self
                .flatMap(otherClass -> getDiff(otherClass.getRtq(), ec.getRtq()).entrySet().stream()) // Get all differences
                .filter(entry -> entry.getValue() != null) // Remove nulls
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1)); // Merge differences
    }

    public Map<String, Object> getOrCalculateClassFields() {
        if (classFields == null || classFields.isEmpty()) {
            this.setClassFields(calculateClassDifferences());
        }

        return classFields;
    }
}
