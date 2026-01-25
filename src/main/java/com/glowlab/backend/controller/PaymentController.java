package com.glowlab.backend.controller;

import com.glowlab.backend.dto.response.PaymentDTO;
import com.glowlab.backend.entity.Order;
import com.glowlab.backend.repository.OrderRepository;
import com.glowlab.backend.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderRepository orderRepository;

    // 1. Tạo Link thanh toán
    @GetMapping("/create_payment/{orderId}")
    public ResponseEntity<?> createPayment(HttpServletRequest request, @PathVariable UUID orderId) {
        PaymentDTO paymentDTO = paymentService.createVnPayPayment(request, orderId);
        return ResponseEntity.ok(paymentDTO);
    }

    // 2. Nhận kết quả từ VNPay trả về
    @GetMapping("/vn-pay-callback")
    public void paymentCallback(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String status = request.getParameter("vnp_ResponseCode");
        String orderId = request.getParameter("vnp_TxnRef");
        
        if ("00".equals(status)) {
            // Thanh toán thành công -> Update DB
            Order order = orderRepository.findById(UUID.fromString(orderId)).orElse(null);
            if (order != null) {
                order.setStatus("PAID"); // Cập nhật trạng thái
                orderRepository.save(order);
            }
            // Chuyển hướng người dùng về trang Front-end báo thành công
            response.sendRedirect("http://localhost:8080/payment-success?orderId=" + orderId); 
        } else {
            // Thất bại
            response.sendRedirect("http://localhost:8080/payment-failed");
        }
    }
}