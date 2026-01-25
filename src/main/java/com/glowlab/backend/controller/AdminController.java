package com.glowlab.backend.controller;

import com.glowlab.backend.dto.request.ProductRequest;
import com.glowlab.backend.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // 1. Xem thống kê
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // 2. Xem tất cả đơn hàng
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders() {
        return ResponseEntity.ok(adminService.getAllOrders());
    }

    // 3. Cập nhật trạng thái đơn hàng
    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable UUID orderId, @RequestParam String status) {
        adminService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok("Order status updated to: " + status);
    }

    // 4. THÊM SẢN PHẨM MỚI (CREATE)
    @PostMapping("/products") // 👈 Bạn đã thiếu dòng này
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest request) { // 👈 Thiếu @RequestBody
        adminService.createProduct(request);
        return ResponseEntity.ok("Product created successfully");
    }

    // 5. CẬP NHẬT SẢN PHẨM (UPDATE)
    @PutMapping("/products/{id}") // 👈 Bạn đã thiếu dòng này
    public ResponseEntity<?> updateProduct(@PathVariable UUID id, @RequestBody ProductRequest request) {
        adminService.updateProduct(id, request);
        return ResponseEntity.ok("Product updated successfully");
    }

    // 6. XÓA SẢN PHẨM (DELETE)
    @DeleteMapping("/products/{id}") // 👈 Bạn đã thiếu dòng này
    public ResponseEntity<?> deleteProduct(@PathVariable UUID id) {
        adminService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted successfully");
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }
}