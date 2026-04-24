package com.dohoanganh.session15_03.controller;

import com.dohoanganh.session15_03.entity.OrderStatus;
import com.dohoanganh.session15_03.service.OrderHistoryResult;
import com.dohoanganh.session15_03.service.OrderHistoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class OrderController {

    private final OrderHistoryService orderHistoryService;

    public OrderController(OrderHistoryService orderHistoryService) {
        this.orderHistoryService = orderHistoryService;
    }

    @GetMapping("/")
    public String redirectToOrders() {
        // Chuyển trang chủ về trang bài tập để demo nhanh
        return "redirect:/orders";
    }

    @GetMapping("/orders")
    public String getOrderHistory(@RequestParam(defaultValue = "1") Long userId,
                                  @RequestParam(defaultValue = "ALL") String status,
                                  @RequestParam(defaultValue = "0") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(defaultValue = "createdAt") String sortBy,
                                  @RequestParam(defaultValue = "desc") String direction,
                                  Model model) {

        // Gọi service để xử lý toàn bộ lọc + phân trang + sắp xếp an toàn
        OrderHistoryResult result = orderHistoryService.getOrderHistory(userId, status, page, size, sortBy, direction);

        model.addAttribute("orders", result.getOrderPage().getContent());
        model.addAttribute("currentPage", result.getSafePage());
        model.addAttribute("totalPages", result.getOrderPage().getTotalPages());
        model.addAttribute("totalItems", result.getOrderPage().getTotalElements());

        // Giữ lại state để khi bấm chuyển trang hoặc sort thì không mất bộ lọc
        model.addAttribute("userId", userId);
        model.addAttribute("size", size);
        model.addAttribute("sortBy", result.getSafeSortBy());
        model.addAttribute("direction", result.getSafeDirection());
        model.addAttribute("selectedStatus", result.getSelectedStatus() == null ? "ALL" : result.getSelectedStatus().name());

        model.addAttribute("statusLabels", getStatusLabels());

        return "orders";
    }

    private Map<String, String> getStatusLabels() {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("ALL", "Tất cả trạng thái");
        labels.put(OrderStatus.DANG_GIAO.name(), "Đang giao");
        labels.put(OrderStatus.DA_HUY.name(), "Đã hủy");
        labels.put(OrderStatus.DA_GIAO.name(), "Đã giao");
        return labels;
    }
}


