package com.dohoanganh.session15_03;

import com.dohoanganh.session15_03.entity.Order;
import com.dohoanganh.session15_03.repository.OrderRepository;
import com.dohoanganh.session15_03.service.OrderHistoryResult;
import com.dohoanganh.session15_03.service.OrderHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Session1503ApplicationTests {

    @Test
    void shouldClampNegativePageToFirstPage() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderHistoryService service = new OrderHistoryService(repository);

        Page<Order> page0 = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(repository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page0);

        // page = -5 phải được đưa về 0
        OrderHistoryResult result = service.getOrderHistory(1L, "ALL", -5, 10, "createdAt", "desc");

        assertEquals(0, result.getSafePage());
    }

    @Test
    void shouldFallbackDefaultSortWhenSortByInvalid() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderHistoryService service = new OrderHistoryService(repository);

        Page<Order> page0 = new PageImpl<>(Collections.emptyList(), PageRequest.of(0, 10), 0);
        when(repository.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page0);

        // sortBy không hợp lệ phải rơi về createdAt
        OrderHistoryResult result = service.getOrderHistory(1L, "ALL", 0, 10, "cot_linh_tinh", "asc");

        assertEquals("createdAt", result.getSafeSortBy());
    }

}
