package com.dohoanganh.session15_03.service;

import com.dohoanganh.session15_03.entity.Order;
import com.dohoanganh.session15_03.entity.OrderStatus;
import com.dohoanganh.session15_03.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OrderHistoryService {

    // Chỉ cho phép sort theo các cột hợp lệ để tránh lỗi khi user nhập bậy trên URL
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "totalAmount");
    private static final String DEFAULT_SORT_FIELD = "createdAt";
    private static final String DEFAULT_DIRECTION = "desc";

    private final OrderRepository orderRepository;

    public OrderHistoryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderHistoryResult getOrderHistory(Long userId,
                                              String status,
                                              Integer page,
                                              Integer size,
                                              String sortBy,
                                              String direction) {

        // Bẫy 1: nếu page âm thì ép về trang đầu tiên
        int safePage = (page == null || page < 0) ? 0 : page;
        int safeSize = (size == null || size <= 0) ? 10 : size;

        // Bẫy 2: sortBy không hợp lệ thì dùng mặc định createdAt
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : DEFAULT_SORT_FIELD;

        // direction không hợp lệ thì dùng desc cho dễ nhìn đơn mới nhất trước
        String safeDirection = "asc".equalsIgnoreCase(direction) ? "asc" : DEFAULT_DIRECTION;
        Sort sort = "asc".equalsIgnoreCase(safeDirection)
                ? Sort.by(safeSortBy).ascending()
                : Sort.by(safeSortBy).descending();

        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        OrderStatus selectedStatus = parseStatus(status);

        Page<Order> orderPage = selectedStatus == null
                ? orderRepository.findByUserId(userId, pageable)
                : orderRepository.findByUserIdAndStatus(userId, selectedStatus, pageable);

        // Bẫy 1 (tiếp): nếu page lớn hơn tổng trang, tự động nhảy về trang cuối
        if (orderPage.getTotalPages() > 0 && safePage >= orderPage.getTotalPages()) {
            safePage = orderPage.getTotalPages() - 1;
            pageable = PageRequest.of(safePage, safeSize, sort);
            orderPage = selectedStatus == null
                    ? orderRepository.findByUserId(userId, pageable)
                    : orderRepository.findByUserIdAndStatus(userId, selectedStatus, pageable);
        }

        return new OrderHistoryResult(orderPage, safePage, safeSortBy, safeDirection, selectedStatus);
    }

    private OrderStatus parseStatus(String status) {
        // "ALL" hoặc rỗng nghĩa là không lọc theo trạng thái
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return null;
        }

        try {
            return OrderStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            // Nếu status sai thì coi như không lọc để không văng lỗi 500
            return null;
        }
    }
}

