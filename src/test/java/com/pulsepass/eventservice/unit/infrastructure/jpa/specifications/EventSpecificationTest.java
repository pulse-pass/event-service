package com.pulsepass.eventservice.unit.infrastructure.jpa.specifications;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyChar;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pulsepass.eventservice.domain.entities.EventStatusEnum;
import com.pulsepass.eventservice.infrastructure.jpa.entities.EventEntity;
import com.pulsepass.eventservice.infrastructure.jpa.specifications.EventSpecification;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@SuppressWarnings("unchecked")
class EventSpecificationTest {

    private Root<EventEntity> root;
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
    void withFilters_organizationKeyGiven_filtersByEqualOnOrganizationKey() {
        Path<Object> organizationKeyPath = mock(Path.class);
        Predicate equalPredicate = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        when(root.get("organizationKey")).thenReturn(organizationKeyPath);
        when(criteriaBuilder.equal(organizationKeyPath, "organization-key")).thenReturn(equalPredicate);
        when(criteriaBuilder.and(conjunction, equalPredicate)).thenReturn(combined);

        Predicate result = EventSpecification.withFilters("organization-key", null, null)
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(combined);
        verify(criteriaBuilder, never()).like(any(), anyString(), anyChar());
    }

    @Test
    void withFilters_eventStatusGiven_filtersByEqualOnStatusEnumeratorName() {
        Path<Object> statusPath = mock(Path.class);
        Path<Object> enumeratorPath = mock(Path.class);
        Predicate equalPredicate = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        when(root.get("eventStatus")).thenReturn(statusPath);
        when(statusPath.get("enumerator")).thenReturn(enumeratorPath);
        when(criteriaBuilder.equal(enumeratorPath, "DRAFT")).thenReturn(equalPredicate);
        when(criteriaBuilder.and(conjunction, equalPredicate)).thenReturn(combined);

        Predicate result = EventSpecification.withFilters(null, EventStatusEnum.DRAFT, null)
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(combined);
    }

    @Test
    void withFilters_nameGiven_filtersByPrefixLikeOnName() {
        Path<String> namePath = mock(Path.class);
        Predicate nameLike = mock(Predicate.class);
        Predicate combined = mock(Predicate.class);
        when(root.<String>get("name")).thenReturn(namePath);
        when(criteriaBuilder.like(namePath, "Rock%", '\\')).thenReturn(nameLike);
        when(criteriaBuilder.and(conjunction, nameLike)).thenReturn(combined);

        Predicate result = EventSpecification.withFilters(null, null, "Rock")
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(combined);
        verify(criteriaBuilder, never()).equal(any(), any(Object.class));
    }

    @Test
    void withFilters_nameWithWildcardsAndBackslash_escapesThemBeforeTheTrailingWildcard() {
        Path<String> namePath = mock(Path.class);
        when(root.<String>get("name")).thenReturn(namePath);

        EventSpecification.withFilters(null, null, "a%b_c\\d").toPredicate(root, query, criteriaBuilder);

        verify(criteriaBuilder).like(namePath, "a\\%b\\_c\\\\d%", '\\');
    }

    @Test
    void withFilters_allFiltersGiven_combinesAllWithAnd() {
        Path<Object> organizationKeyPath = mock(Path.class);
        Path<Object> statusPath = mock(Path.class);
        Path<Object> enumeratorPath = mock(Path.class);
        Path<String> namePath = mock(Path.class);
        Predicate organizationEqual = mock(Predicate.class);
        Predicate statusEqual = mock(Predicate.class);
        Predicate nameLike = mock(Predicate.class);
        Predicate first = mock(Predicate.class);
        Predicate second = mock(Predicate.class);
        Predicate third = mock(Predicate.class);
        when(root.get("organizationKey")).thenReturn(organizationKeyPath);
        when(root.get("eventStatus")).thenReturn(statusPath);
        when(statusPath.get("enumerator")).thenReturn(enumeratorPath);
        when(root.<String>get("name")).thenReturn(namePath);
        when(criteriaBuilder.equal(organizationKeyPath, "organization-key")).thenReturn(organizationEqual);
        when(criteriaBuilder.equal(enumeratorPath, "PUBLISHED")).thenReturn(statusEqual);
        when(criteriaBuilder.like(namePath, "Rock%", '\\')).thenReturn(nameLike);
        when(criteriaBuilder.and(conjunction, organizationEqual)).thenReturn(first);
        when(criteriaBuilder.and(first, statusEqual)).thenReturn(second);
        when(criteriaBuilder.and(second, nameLike)).thenReturn(third);

        Predicate result = EventSpecification.withFilters("organization-key", EventStatusEnum.PUBLISHED, "Rock")
                .toPredicate(root, query, criteriaBuilder);

        assertThat(result).isSameAs(third);
    }

    @Test
    void withFilters_nullAndEmptyFilters_returnsConjunctionOnly() {
        Predicate nullResult = EventSpecification.withFilters(null, null, null)
                .toPredicate(root, query, criteriaBuilder);
        Predicate emptyResult = EventSpecification.withFilters(null, null, "")
                .toPredicate(root, query, criteriaBuilder);

        assertThat(nullResult).isSameAs(conjunction);
        assertThat(emptyResult).isSameAs(conjunction);
        verify(criteriaBuilder, never()).like(any(), anyString(), anyChar());
        verify(criteriaBuilder, never()).equal(any(), any(Object.class));
    }
}
