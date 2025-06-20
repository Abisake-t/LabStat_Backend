package com.scube.bx.backend.db.entity;

import com.scube.audit.auditable.entity.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = UIField.TABLE_NAME)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Audited
public class UIField extends AuditableEntity {
    public static final String TABLE_NAME = "ui_field";

    @Size(max = 255)
    @Column(unique = true, nullable = false)
    private String name;
    @Size(max = 255)
    @Column(nullable = false)
    private String friendly;
    @Size(max = 255)
    private String type;
    private Boolean hidden;
    private Integer displayOrder;
    @Size(max = 255)
    private String valueType;
    private Boolean required;
    @Column(nullable = false)
    private Boolean isGroup;

    @Column(name = "tags", columnDefinition = "text[]")
    private List<String> tags = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "parent_id", referencedColumnName = "id")
    private UIField parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UIField> children = new ArrayList<>();
}