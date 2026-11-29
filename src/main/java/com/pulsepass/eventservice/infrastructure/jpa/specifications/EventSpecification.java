package com.pulsepass.eventservice.infrastructure.jpa.specifications;

import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventEntity;
import org.springframework.data.jpa.domain.Specification;

public final class EventSpecification {

    private static final char ESCAPE_CHARACTER = '\\';

    private EventSpecification() {
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    public static Specification<EventEntity> withFilters(
            String organizationKey, EventStatusEnum eventStatus, String name) {
        return (root, query, criteriaBuilder) -> {
            var predicate = criteriaBuilder.conjunction();
            if (organizationKey != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(root.get("organizationKey"), organizationKey)
                );
            }
            if (eventStatus != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(root.get("eventStatus").get("enumerator"), eventStatus.name())
                );
            }
            if (name != null && !name.isEmpty()) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.like(root.get("name"), escapeLike(name) + "%", ESCAPE_CHARACTER)
                );
            }
            return predicate;
        };
    }
}
