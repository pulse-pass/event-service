package com.pulsepass.eventservice.domain.entities;

import java.time.LocalDateTime;

public class City {

    private Long id;
    private String cityKey;
    private State state;
    private Integer ibgeCode;
    private String name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public City() {
    }

    public City(
            Long id,
            String cityKey,
            State state,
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

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCityKey() {
        return this.cityKey;
    }

    public void setCityKey(String cityKey) {
        this.cityKey = cityKey;
    }

    public State getState() {
        return this.state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public Integer getIbgeCode() {
        return this.ibgeCode;
    }

    public void setIbgeCode(Integer ibgeCode) {
        this.ibgeCode = ibgeCode;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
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
}
