package com.glowlab.backend.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class DashboardResponse {
    private BigDecimal totalRevenue; // Tổng doanh thu
    private Long totalOrders;        // Tổng số đơn
    private Long totalProducts;      // Tổng số sản phẩm
    private Long totalUsers;         // Tổng số thành viên
}