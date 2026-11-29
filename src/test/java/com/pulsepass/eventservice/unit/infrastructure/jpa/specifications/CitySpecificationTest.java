package com.pulsepass.eventservice.unit.infrastructure.jpa.specifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.infrastructure.jpa.entities.CityEntity;
import com.pulsepass.eventservice.infrastructure.jpa.specifications.CitySpecification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("unchecked")
class CitySpecificationTest {

    private Root<CityEntity> root;
    private CriteriaQuery<?> query;
    private CriteriaBuilder criteriaBuilder;
    private Predicate conjunction;

    @BeforeEach
    void setUp() {
        root = mock(Root.class);
        query = mock(CriteriaQuery.class);
        criteriaBuilder = mock(CriteriaBuilder.class);
        conjunction = mock(Predicate.class);
        when(criteriaBuilder.conjunction()).thenReturn(conjunction);
    }

    @Test
    void withFilters_stateKeyGiven_filtersByEqualOnStateKey() {
        Path<Object> statePath = mock(Path.class);
        Path<Object> stateKeyPath = mock(Path.class);
        Predicate equalPredicate = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        when(root.get("state")).thenReturn(statePath);
        when(statePath.get("stateKey")).thenReturn(stateKeyPath);
        when(criteriaBuilder.equal(stateKeyPath, "state-key")).thenReturn(equalPredicate);
        when(criteriaBuilder.and(conjunction, equalPredicate)).thenReturn(combined);

        Predicate result = CitySpecification.withFilters("state-key", null)
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(combined);
        verify(criteriaBuilder, never()).like(any(), anyString(), anyChar());
    }

    @Test
    void withFilters_nameGiven_filtersByPrefixLikeOnName() {
        Path<String> namePath = mock(Path.class);
        Predicate nameLike = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        when(root.<String>get("name")).thenReturn(namePath);
        when(criteriaBuilder.like(namePath, "Porto%", '\\')).thenReturn(nameLike);
        when(criteriaBuilder.and(conjunction, nameLike)).thenReturn(combined);

        Predicate result = CitySpecification.withFilters(null, "Porto")
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(combined);
        verify(criteriaBuilder, never()).equal(any(), any(Object.class));
    }

    @Test
    void withFilters_nameWithWildcardsAndBackslash_escapesThemBeforeTheTrailingWildcard() {
        Path<String> namePath = mock(Path.class);
        when(root.<String>get("name")).thenReturn(namePath);

        CitySpecification.withFilters(null, "a%b_c\\d").toPredicate(root, query, criteriaBuilder);

        verify(criteriaBuilder).like(namePath, "a\\%b\\_c\\\\d%", '\\');
    }

    @Test
    void withFilters_stateKeyAndNameGiven_combinesBothWithAnd() {
        Path<Object> statePath = mock(Path.class);
        Path<Object> stateKeyPath = mock(Path.class);
        Path<String> namePath = mock(Path.class);
        Predicate equalPredicate = mock(Predicate.class);
        Predicate nameLike = mock(Predicate.class);
        Predicate stateCombined = mock(Predicate.class);
        Predicate bothCombined = mock(Predicate.class);
        when(root.get("state")).thenReturn(statePath);
        when(statePath.get("stateKey")).thenReturn(stateKeyPath);
        when(root.<String>get("name")).thenReturn(namePath);
        when(criteriaBuilder.equal(stateKeyPath, "state-key")).thenReturn(equalPredicate);
        when(criteriaBuilder.like(namePath, "Porto%", '\\')).thenReturn(nameLike);
        when(criteriaBuilder.and(conjunction, equalPredicate)).thenReturn(stateCombined);
        when(criteriaBuilder.and(stateCombined, nameLike)).thenReturn(bothCombined);

        Predicate result = CitySpecification.withFilters("state-key", "Porto")
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(bothCombined);
    }

    @Test
    void withFilters_nullAndEmptyFilters_returnsConjunctionOnly() {
        Predicate nullResult = CitySpecification.withFilters(null, null).toPredicate(root, query, criteriaBuilder);
        Predicate emptyResult = CitySpecification.withFilters("", "").toPredicate(root, query, criteriaBuilder);

        assertThat(nullResult).isSameAs(conjunction);
        assertThat(emptyResult).isSameAs(conjunction);
        verify(criteriaBuilder, never()).like(any(), anyString(), anyChar());
        verify(criteriaBuilder, never()).equal(any(), any(Object.class));
    }
}
