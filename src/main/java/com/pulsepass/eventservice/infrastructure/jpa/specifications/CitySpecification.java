package com.pulsepass.eventservice.infrastructure.jpa.specifications;

import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import org.springframework.data.jpa.domain.Specification;

public final class CitySpecification {

    private static final char ESCAPE_CHARACTER = '\\';

    private CitySpecification() {
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    public static Specification<CityEntity> withFilters(String stateKey, String name) {
        return (root, query, criteriaBuilder) -> {
            var predicate = criteriaBuilder.conjunction();
            if (stateKey != null && !stateKey.isEmpty()) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(root.get("state").get("stateKey"), stateKey)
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
