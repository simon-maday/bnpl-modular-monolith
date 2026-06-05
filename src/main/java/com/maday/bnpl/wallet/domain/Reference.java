package com.maday.bnpl.wallet.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.util.Objects;

@Embeddable
public class Reference {

    @Column(name = "reference_id", nullable = false)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "reference_type", nullable = false)
    private ReferenceType type;

    protected Reference() {}

    protected Reference(String id, ReferenceType type) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Reference id cannot be empty");
        }
        if (type == null) {
            throw new IllegalArgumentException("Reference type cannot be null");
        }

        this.id = id;
        this.type = type;
    }

    public static Reference of(String id, ReferenceType type) {
        return new Reference(id, type);
    }

    public String getId() {
        return id;
    }

    public ReferenceType getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reference that)) return false;
        return id.equals(that.id) && type == that.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type);
    }
}
