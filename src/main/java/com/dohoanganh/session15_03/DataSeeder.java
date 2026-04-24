package com.dohoanganh.session15_03;

import com.dohoanganh.session15_03.entity.Order;
import com.dohoanganh.session15_03.entity.OrderStatus;
import com.dohoanganh.session15_03.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final OrderRepository orderRepository;

    public DataSeeder(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        // Chỉ tạo dữ liệu mẫu lần đầu để không bị trùng khi restart app
        if (orderRepository.count() > 0) {
            return;
        }

        List<Order> sampleOrders = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            OrderStatus status;
            if (i % 3 == 0) {
                status = OrderStatus.DA_HUY;
            } else if (i % 2 == 0) {
                status = OrderStatus.DANG_GIAO;
            } else {
                status = OrderStatus.DA_GIAO;
            }

            // User 1 có nhiều đơn để tiện test phân trang
            sampleOrders.add(new Order(
                    1L,
                    LocalDateTime.now().minusDays(i),
                    BigDecimal.valueOf(100_000L + i * 25_000L),
                    status
            ));
        }

        for (int i = 1; i <= 6; i++) {
            // User 2 có ít đơn để dễ test lọc theo user
            sampleOrders.add(new Order(
                    2L,
                    LocalDateTime.now().minusDays(i + 2L),
                    BigDecimal.valueOf(80_000L + i * 10_000L),
                    OrderStatus.DANG_GIAO
            ));
        }

        orderRepository.saveAll(sampleOrders);
    }
}

