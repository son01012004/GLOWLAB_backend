package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.ProductRequest;
import com.glowlab.backend.dto.response.DashboardResponse;
import com.glowlab.backend.dto.response.OrderResponse;
import com.glowlab.backend.dto.response.UserResponse;
import com.glowlab.backend.entity.Order;
import com.glowlab.backend.entity.OrderItem;
import com.glowlab.backend.repository.OrderRepository;
import com.glowlab.backend.repository.ProductRepository;
import com.glowlab.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.glowlab.backend.dto.request.ProductRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // 1. Dashboard
    public DashboardResponse getDashboardStats() {
        List<Order> paidOrders = orderRepository.findAll().stream()
                .filter(o -> "PAID".equals(o.getStatus()) || "COMPLETED".equals(o.getStatus()))
                .collect(Collectors.toList());

        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return DashboardResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(orderRepository.count())
                .totalProducts(productRepository.count())
                .totalUsers(userRepository.count())
                .build();
    }

    // 2. Lấy tất cả đơn hàng (ĐÃ SỬA: Đặt Transactional ở đây)
    @Transactional(readOnly = true) // <--- QUAN TRỌNG: PHẢI ĐẶT Ở ĐÂY
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt())) 
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    // 3. Cập nhật trạng thái
    @Transactional // <--- Đặt Transactional thường cho hàm ghi dữ liệu
    public void updateOrderStatus(UUID orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        order.setStatus(newStatus);
        orderRepository.save(order);
    }

    // Helper map DTO
    private OrderResponse mapToOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream().map(this::mapToItemResponse).collect(Collectors.toList()))
                .build();
    }

    private OrderResponse.OrderItemResponse mapToItemResponse(OrderItem item) {
        return OrderResponse.OrderItemResponse.builder()
                .productName(item.getProduct().getName())
                .productBrand(item.getProduct().getBrand())
                .productImageUrl(item.getProduct().getImageUrl())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .build();
    }
// 4. THÊM SẢN PHẨM MỚI (CREATE)
    @Transactional
    public void createProduct(ProductRequest request) {
        // Tạo Entity từ Request
        com.glowlab.backend.entity.Product product = com.glowlab.backend.entity.Product.builder()
                .name(request.getName())
                .brand(request.getBrand())
                .price(request.getPrice())
                .description(request.getDescription())
                .skinType(request.getSkinType())
                .imageUrl(request.getImageUrl())
                .ratingAvg(0.0) // Mặc định 0 sao
                .build();
        
        productRepository.save(product);
    }

    // 5. CẬP NHẬT SẢN PHẨM (UPDATE)
    @Transactional
    public void updateProduct(UUID productId, ProductRequest request) {
        com.glowlab.backend.entity.Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Cập nhật các trường
        product.setName(request.getName());
        product.setBrand(request.getBrand());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setSkinType(request.getSkinType());
        product.setImageUrl(request.getImageUrl());
        
        productRepository.save(product);
    }

    // 6. XÓA SẢN PHẨM (DELETE)
    @Transactional
    public void deleteProduct(UUID productId) {
        if (!productRepository.existsById(productId)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(productId);
    }
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> UserResponse.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .createdAt(user.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
}