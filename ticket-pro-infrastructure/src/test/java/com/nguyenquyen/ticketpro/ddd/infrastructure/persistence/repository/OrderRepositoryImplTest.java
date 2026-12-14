package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryImplTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private OrderRepositoryImpl orderRepository;

    @Test
    void findAll_throwsWhenYearMonthInvalid() {
        assertThrows(IllegalArgumentException.class, () -> orderRepository.findAll("2026-12", 1L));
        assertThrows(IllegalArgumentException.class, () -> orderRepository.findAll("202612; DROP TABLE order_202612", 1L));
        assertThrows(IllegalArgumentException.class, () -> orderRepository.findAll(null, 1L));
    }

    @Test
    void findAll_filtersByUserIdInSql() {
        when(entityManager.createNativeQuery(contains("WHERE user_id = :userId"))).thenReturn(query);
        when(query.setParameter("userId", 42L)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        List<Object[]> result = orderRepository.findAll("202612", 42L);

        assertEquals(0, result.size());
        verify(query).setParameter("userId", 42L);
    }

    @Test
    void findPage_filtersByUserIdAndCursor() {
        when(entityManager.createNativeQuery(contains("WHERE user_id = :userId AND id < :lastId"))).thenReturn(query);
        when(query.setParameter("userId", 7L)).thenReturn(query);
        when(query.setParameter("lastId", 100L)).thenReturn(query);
        when(query.setParameter("limit", 20)).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());

        List<Object[]> result = orderRepository.findPage("202612", 7L, 100L, 20);

        assertEquals(0, result.size());
        verify(query).setParameter("userId", 7L);
        verify(query).setParameter("lastId", 100L);
        verify(query).setParameter("limit", 20);
    }
}
