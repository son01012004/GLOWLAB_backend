package com.glowlab.backend.service;

import com.glowlab.backend.dto.response.OrderResponse;
import com.glowlab.backend.entity.Order;
import com.glowlab.backend.entity.OrderItem;
import com.glowlab.backend.entity.User;
import com.glowlab.backend.repository.OrderRepository;
import com.glowlab.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders() {
        // 1. Lấy User hiện tại
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        // 2. Lấy danh sách Order từ DB
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());

        // 3. Convert sang DTO Response
        return orders.stream().map(order -> OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::mapToItemResponse).collect(Collectors.toList()))
                .build()
        ).collect(Collectors.toList());
    }

    // Helper method để map từng item
    private OrderResponse.OrderItemResponse mapToItemResponse(OrderItem item) {
        return OrderResponse.OrderItemResponse.builder()
                .productName(item.getProduct().getName())
                .productBrand(item.getProduct().getBrand())
                .productImageUrl(item.getProduct().getImageUrl())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
}