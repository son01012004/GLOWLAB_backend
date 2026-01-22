package com.glowlab.backend.repository;

import com.glowlab.backend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    // Xóa tất cả item trong giỏ của Cart ID nào đó (Dùng khi Checkout thành công)
    void deleteByCartId(UUID cartId);
}