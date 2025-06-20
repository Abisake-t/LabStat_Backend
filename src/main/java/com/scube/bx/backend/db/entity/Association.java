package com.scube.bx.backend.db.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.hibernate.envers.Audited;

@Entity
@Table(
        name = Association.TABLE_NAME,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "association_unique",
                        columnNames = {
                                Association.PARENT_ASSOCIATION_TYPE,
                                Association.PARENT_ID,
                                Association.CHILD_ASSOCIATION_TYPE,
                                Association.CHILD_ID
                        }
                )
        },
        indexes = {
                @Index(name = "idx_association_parent_types", columnList = Association.PARENT_ASSOCIATION_TYPE + ", " + Association.PARENT_ID),
                @Index(name = "idx_association_child_types", columnList = Association.CHILD_ASSOCIATION_TYPE + ", " + Association.CHILD_ID)
        }
)
@Getter
@NoArgsConstructor
@Accessors(chain = true)
@Audited
public class Association extends BaseEntity {
    public static final String TABLE_NAME = "association";
    public static final String ASSOCIATION_ID = "association_id";
    public static final String PARENT_ASSOCIATION_TYPE = "parent_association_type";
    public static final String PARENT_ID = "parent_id";
    public static final String CHILD_ASSOCIATION_TYPE = "child_association_type";
    public static final String CHILD_ID = "child_id";

    @Enumerated(EnumType.STRING)
    @Column(name = PARENT_ASSOCIATION_TYPE, nullable = false)
    private AssociationType parentAssociationType;

    @Column(name = PARENT_ID, nullable = false)
    private Long parentId;

    @Enumerated(EnumType.STRING)
    @Column(name = CHILD_ASSOCIATION_TYPE, nullable = false)
    private AssociationType childAssociationType;

    @Column(name = CHILD_ID, nullable = false)
    private Long childId;

    public Association setParent(Associable parent) {
        this.parentAssociable = parent;
        this.parentId = parent.getId();
        this.parentAssociationType = parent.getAssociationType();
        return this;
    }

    public Association setChild(Associable child) {
        this.childAssociable = child;
        this.childId = child.getId();
        this.childAssociationType = child.getAssociationType();
        return this;
    }

    @Transient
    private Associable parentAssociable;

    @Transient
    private Associable childAssociable;

    public Association(Associable parent, Associable child) {
        this.setParent(parent);
        this.setChild(child);
    }

    public String getTableName() {
        return TABLE_NAME;
    }
}
