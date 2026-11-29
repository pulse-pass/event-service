package com.pulsepass.eventservice.domain;

public interface UnitOfWork {

    void begin();

    void commit();

    void rollback();

    boolean isActive();
}
