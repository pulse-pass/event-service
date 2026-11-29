package com.pulsepass.eventservice.infrastructure.jpa.entities;

import com.pulsepass.eventservice.domain.entities.City;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "city")
public class CityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "city_key", nullable = false, unique = true, length = 36)
    private String cityKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id", nullable = false)
    private StateEntity state;

    @Column(name = "ibge_code", nullable = false, unique = true)
    private Integer ibgeCode;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public CityEntity() {
    }

    public CityEntity(
            Long id,
            String cityKey,
            StateEntity state,
            Integer ibgeCode,
            String name,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.cityKey = cityKey;
        this.state = state;
        this.ibgeCode = ibgeCode;
        this.name = name;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static CityEntity fromDomain(City domain) {
        return new CityEntity(
                domain.getId(),
                domain.getCityKey(),
                StateEntity.fromDomain(domain.getState()),
                domain.getIbgeCode(),
                domain.getName(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }

    public City toDomain() {
        return new City(
                this.id,
                this.cityKey,
                this.state.toDomain(),
                this.ibgeCode,
                this.name,
                this.createdAt,
                this.updatedAt
        );
    }
}
