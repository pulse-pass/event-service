package com.pulsepass.eventservice.infrastructure.jpa.entities;

import com.pulsepass.eventservice.domain.entities.State;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "state")
public class StateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "state_key", nullable = false, unique = true, length = 36)
    private String stateKey;

    @Column(name = "ibge_code", nullable = false, unique = true)
    private Integer ibgeCode;

    @Column(name = "acronym", nullable = false, unique = true, length = 2)
    private String acronym;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public StateEntity() {
    }

    public StateEntity(
            Long id,
            String stateKey,
            Integer ibgeCode,
            String acronym,
            String name,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.stateKey = stateKey;
        this.ibgeCode = ibgeCode;
        this.acronym = acronym;
        this.name = name;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static StateEntity fromDomain(State domain) {
        return new StateEntity(
                domain.getId(),
                domain.getStateKey(),
                domain.getIbgeCode(),
                domain.getAcronym(),
                domain.getName(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }

    public State toDomain() {
        return new State(
                this.id,
                this.stateKey,
                this.ibgeCode,
                this.acronym,
                this.name,
                this.createdAt,
                this.updatedAt
        );
    }
}
