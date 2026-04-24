package com.dohoanganh.session15_03.service;

import com.dohoanganh.session15_03.entity.Order;
import com.dohoanganh.session15_03.entity.OrderStatus;
import org.springframework.data.domain.Page;

public class OrderHistoryResult {

    private final Page<Order> orderPage;
    private final int safePage;
    private final String safeSortBy;
    private final String safeDirection;
    private final OrderStatus selectedStatus;

    public OrderHistoryResult(Page<Order> orderPage,
                              int safePage,
                              String safeSortBy,
                              String safeDirection,
                              OrderStatus selectedStatus) {
        this.orderPage = orderPage;
        this.safePage = safePage;
        this.safeSortBy = safeSortBy;
        this.safeDirection = safeDirection;
        this.selectedStatus = selectedStatus;
    }

    public Page<Order> getOrderPage() {
        return orderPage;
    }

    public int getSafePage() {
        return safePage;
    }

    public String getSafeSortBy() {
        return safeSortBy;
    }

    public String getSafeDirection() {
        return safeDirection;
    }

    public OrderStatus getSelectedStatus() {
        return selectedStatus;
    }
}

