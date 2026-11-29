package com.pulsepass.eventservice.domain.entities;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

public class Event {

    private Long id;
    private String eventKey;
    private String organizationKey;
    private City city;
    private String name;
    private String description;
    private String venueName;
    private String address;
    private String coverImageUrl;
    private LocalDateTime startsAt;
    private LocalDateTime gatesOpenAt;
    private LocalDateTime salesOpenAt;
    private EventStatus eventStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Event() {
    }

    public Event(
            String eventKey,
            String organizationKey,
            City city,
            String name,
            String description,
            String venueName,
            String address,
            String coverImageUrl,
            LocalDateTime startsAt,
            LocalDateTime gatesOpenAt,
            LocalDateTime salesOpenAt,
            EventStatus eventStatus
    ) {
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
    }

    public Event(
            Long id,
            String eventKey,
            String organizationKey,
            City city,
            String name,
            String description,
            String venueName,
            String address,
            String coverImageUrl,
            LocalDateTime startsAt,
            LocalDateTime gatesOpenAt,
            LocalDateTime salesOpenAt,
            EventStatus eventStatus,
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

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventKey() {
        return this.eventKey;
    }

    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }

    public String getOrganizationKey() {
        return this.organizationKey;
    }

    public void setOrganizationKey(String organizationKey) {
        this.organizationKey = organizationKey;
    }

    public City getCity() {
        return this.city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVenueName() {
        return this.venueName;
    }

    public void setVenueName(String venueName) {
        this.venueName = venueName;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCoverImageUrl() {
        return this.coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public LocalDateTime getStartsAt() {
        return this.startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public LocalDateTime getGatesOpenAt() {
        return this.gatesOpenAt;
    }

    public void setGatesOpenAt(LocalDateTime gatesOpenAt) {
        this.gatesOpenAt = gatesOpenAt;
    }

    public LocalDateTime getSalesOpenAt() {
        return this.salesOpenAt;
    }

    public void setSalesOpenAt(LocalDateTime salesOpenAt) {
        this.salesOpenAt = salesOpenAt;
    }

    public EventStatus getEventStatus() {
        return this.eventStatus;
    }

    public void setEventStatus(EventStatus eventStatus) {
        this.eventStatus = eventStatus;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Map<String, Object> toHistoryData() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("event_key", this.eventKey);
        data.put("organization_key", this.organizationKey);
        data.put("city_key", this.city.getCityKey());
        data.put("name", this.name);
        data.put("description", this.description);
        data.put("venue_name", this.venueName);
        data.put("address", this.address);
        data.put("cover_image_url", this.coverImageUrl);
        data.put("starts_at", this.startsAt.toInstant(ZoneOffset.UTC));
        data.put("gates_open_at", this.gatesOpenAt == null ? null : this.gatesOpenAt.toInstant(ZoneOffset.UTC));
        data.put("sales_open_at", this.salesOpenAt.toInstant(ZoneOffset.UTC));
        data.put("event_status", this.eventStatus.getEnumerator());
        return data;
    }
}
