package com.pulsepass.eventservice.infrastructure.jpa.entities;

import com.pulsepass.eventservice.domain.entities.Event;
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
@Table(name = "event")
public class EventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_key", nullable = false, unique = true, length = 36)
    private String eventKey;

    @Column(name = "organization_key", nullable = false, length = 36)
    private String organizationKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private CityEntity city;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description", nullable = false, length = 600)
    private String description;

    @Column(name = "venue_name", nullable = false, length = 255)
    private String venueName;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "cover_image_url", nullable = false, length = 2048)
    private String coverImageUrl;

    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;

    @Column(name = "gates_open_at")
    private LocalDateTime gatesOpenAt;

    @Column(name = "sales_open_at", nullable = false)
    private LocalDateTime salesOpenAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_status_id", nullable = false)
    private EventStatusEntity eventStatus;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public EventEntity() {
    }

    public EventEntity(
            Long id,
            String eventKey,
            String organizationKey,
            CityEntity city,
            String name,
            String description,
            String venueName,
            String address,
            String coverImageUrl,
            LocalDateTime startsAt,
            LocalDateTime gatesOpenAt,
            LocalDateTime salesOpenAt,
            EventStatusEntity eventStatus,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.eventKey = eventKey;
        this.organizationKey = organizationKey;
        this.city = city;
        this.name = name;
        this.description = description;
        this.venueName = venueName;
        this.address = address;
        this.coverImageUrl = coverImageUrl;
        this.startsAt = startsAt;
        this.gatesOpenAt = gatesOpenAt;
        this.salesOpenAt = salesOpenAt;
        this.eventStatus = eventStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static EventEntity fromDomain(Event domain) {
        return new EventEntity(
                domain.getId(),
                domain.getEventKey(),
                domain.getOrganizationKey(),
                CityEntity.fromDomain(domain.getCity()),
                domain.getName(),
                domain.getDescription(),
                domain.getVenueName(),
                domain.getAddress(),
                domain.getCoverImageUrl(),
                domain.getStartsAt(),
                domain.getGatesOpenAt(),
                domain.getSalesOpenAt(),
                EventStatusEntity.fromDomain(domain.getEventStatus()),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }

    public Event toDomain() {
        return new Event(
                this.id,
                this.eventKey,
                this.organizationKey,
                this.city.toDomain(),
                this.name,
                this.description,
                this.venueName,
                this.address,
                this.coverImageUrl,
                this.startsAt,
                this.gatesOpenAt,
                this.salesOpenAt,
                this.eventStatus.toDomain(),
                this.createdAt,
                this.updatedAt
        );
    }
}
