package com.scube.bx.backend.db.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.envers.Audited;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.function.Function;

@MappedSuperclass
@Getter
@Setter
@Accessors(chain = true)
@Audited
public abstract class Associable extends BaseEntity {
    public static final String ASSOCIATION_TYPE = "association_type";

    @Transient
    @Getter(AccessLevel.NONE)
    private Set<Association> childAssociations = new HashSet<>();

    @Transient
    private transient Function<Associable, Set<Association>> childAssociationGetter;

    @Transient
    @Getter(AccessLevel.NONE)
    private Set<Association> parentAssociations = new HashSet<>();

    @Transient
    private transient Function<Associable, Set<Association>> parentAssociationGetter;

    @Transient
    private Set<Associable> newToBeSavedChildAssociables = new HashSet<>();

    @Transient
    private Set<Associable> newToBeSavedParentAssociables = new HashSet<>();

    @Transient
    private Set<Associable> toBeDeletedChildAssociable = new HashSet<>();

    @Transient
    private Set<Associable> toBeDeletedParentAssociable = new HashSet<>();

    public abstract AssociationType getAssociationType();

    public Set<Association> getChildAssociations() {
        if (ObjectUtils.isEmpty(childAssociations) && ObjectUtils.isEmpty(childAssociationGetter)) {
            return new HashSet<>();
        }
        if (ObjectUtils.isEmpty(childAssociations)) {
            childAssociations = childAssociationGetter.apply(this);
        }
        return childAssociations;
    }

    public Set<Association> getParentAssociations() {
        if (ObjectUtils.isEmpty(parentAssociations) && ObjectUtils.isEmpty(parentAssociationGetter)) {
            return new HashSet<>();
        }
        if (ObjectUtils.isEmpty(parentAssociations)) {
            parentAssociations = parentAssociationGetter.apply(this);
        }
        return parentAssociations;
    }

    public List<Associable> getChildAssociables() {
        return getChildAssociations().stream()
                .map(Association::getChildAssociable)
                .filter(Objects::nonNull)
                .toList();
    }

    public <T extends Associable> List<T> getChildAssociables(Class<T> clazz) {
        return getChildAssociables().stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    public List<Associable> getChildAssociablesByType(AssociationType... associationTypes) {
        return getChildAssociations().stream()
                .filter(a -> ObjectUtils.isEmpty(associationTypes) || ObjectUtils.containsElement(associationTypes, a.getChildAssociationType()))
                .map(Association::getChildAssociable)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<Associable> getParentAssociables() {
        return getParentAssociations().stream()
                .map(Association::getParentAssociable)
                .filter(Objects::nonNull)
                .toList();
    }

    public <T extends Associable> List<T> getParentAssociables(Class<T> clazz) {
        return getParentAssociables().stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .toList();
    }

    public List<Associable> getParentAssociablesByType(AssociationType... associationTypes) {
        return getParentAssociations().stream()
                .filter(a -> ObjectUtils.isEmpty(associationTypes) || ObjectUtils.containsElement(associationTypes, a.getParentAssociationType()))
                .map(Association::getParentAssociable)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<Inference> getInferences() {
        return getChildAssociablesByType(AssociationType.INFERENCE).stream()
                .map(Inference.class::cast)
                .toList();
    }

    public void addBiDirectionalAssociable(Associable associable) {
        if (ObjectUtils.isEmpty(associable)) return;
        addParentAssociable(associable);
        addChildAssociable(associable);
    }

    public List<Association> getNewToBeSavedAssociations() {
        var result = new ArrayList<Association>();
        newToBeSavedChildAssociables.forEach(child -> {
            var hasChildAssociable = getChildAssociables().stream().anyMatch(a -> a.equals(child));
            if (!hasChildAssociable) {
                var association = new Association(this, child);
                result.add(association);
                childAssociations.add(association);
            }
        });
        newToBeSavedParentAssociables.forEach(parent -> {
            var hasParentAssociable = getParentAssociables().stream().anyMatch(a -> a.equals(parent));
            if (!hasParentAssociable) {
                Association association = new Association(parent, this);
                result.add(association);
                parentAssociations.add(association);
            }
        });
        return result;
    }

    public void clearNewToBeSavedAssociations() {
        newToBeSavedChildAssociables.clear();
        newToBeSavedParentAssociables.clear();
    }

    public void addChildAssociable(Associable childAssociable) {
        if (ObjectUtils.isEmpty(childAssociable)) return;
        newToBeSavedChildAssociables.add(childAssociable);
    }

    public void addParentAssociable(Associable parentAssociable) {
        if (ObjectUtils.isEmpty(parentAssociable)) return;
        newToBeSavedParentAssociables.add(parentAssociable);
    }

    public List<Association> getToBeDeletedAssociations() {
        var result = new ArrayList<Association>();
        toBeDeletedChildAssociable.forEach(child -> {
            var foundAssociation = getChildAssociations().stream()
                    .filter(a -> a.getChildAssociable().equals(child))
                    .findFirst();
            foundAssociation.ifPresent(result::add);
        });
        toBeDeletedParentAssociable.forEach(parent -> {
            var foundAssociation = getParentAssociations().stream()
                    .filter(a -> a.getParentAssociable().equals(parent))
                    .findFirst();
            foundAssociation.ifPresent(result::add);
        });

        return result;
    }

    public void clearToBeDeletedAssociations() {
        toBeDeletedChildAssociable.clear();
        toBeDeletedParentAssociable.clear();
    }

    public void removeChildAssociable(Associable childAssociable) {
        if (ObjectUtils.isEmpty(childAssociable)) return;
        toBeDeletedChildAssociable.add(childAssociable);
    }

    public void removeParentAssociable(Associable parentAssociable) {
        if (ObjectUtils.isEmpty(parentAssociable)) return;
        toBeDeletedParentAssociable.add(parentAssociable);
    }
}
