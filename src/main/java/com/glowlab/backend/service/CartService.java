package com.glowlab.backend.service;

import com.glowlab.backend.dto.request.AddToCartRequest;
import com.glowlab.backend.dto.request.CheckoutRequest;
import com.glowlab.backend.dto.request.UpdateCartRequest;
import com.glowlab.backend.dto.response.CartResponse;
import com.glowlab.backend.dto.response.MessageResponse;
import com.glowlab.backend.entity.*;
import com.glowlab.backend.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    // Helper: Lấy User hiện tại
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
    }

    // 1. LẤY GIỎ HÀNG CỦA TÔI
    @Transactional
    public CartResponse getMyCart() {
        User user = getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = Cart.builder().user(user).items(new ArrayList<>()).build();
                    return cartRepository.save(newCart);
                });

        BigDecimal total = BigDecimal.ZERO;
        List<CartResponse.CartItemDTO> itemDTOs = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            BigDecimal subTotal = item.getProduct().getPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(subTotal);

            itemDTOs.add(CartResponse.CartItemDTO.builder()
                    .productId(item.getProduct().getId())
                    .productName(item.getProduct().getName())
                    .productImageUrl(item.getProduct().getImageUrl())
                    .price(item.getProduct().getPrice())
                    .quantity(item.getQuantity())
                    .subTotal(subTotal)
                    .build());
        }

        return CartResponse.builder()
                .id(cart.getId())
                .items(itemDTOs)
                .totalEstimatedPrice(total)
                .build();
    }

    // 2. THÊM VÀO GIỎ
    @Transactional
    public MessageResponse addToCart(AddToCartRequest request) {
        User user = getCurrentUser();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Tìm giỏ hàng, nếu chưa có thì tạo mới
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).items(new ArrayList<>()).build()));

        // Kiểm tra xem sản phẩm đã có trong giỏ chưa
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItem.isPresent()) {
            // Nếu có rồi -> Cộng thêm số lượng
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            // Nếu chưa có -> Tạo item mới
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .build();
            cart.addItem(newItem);
            cartItemRepository.save(newItem);
        }

        return new MessageResponse("Added to cart successfully");
    }

    // 3. CHECKOUT (ĐẶT HÀNG)
    @Transactional
    public MessageResponse checkout(CheckoutRequest request) {
        User user = getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Tạo Đơn hàng (Order)
        Order order = Order.builder()
                .user(user)
                .status("PENDING")
                .shippingAddress(request.getShippingAddress())
                .items(new ArrayList<>())
                .build();

        BigDecimal grandTotal = BigDecimal.ZERO;

        // Chuyển CartItem -> OrderItem
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getProduct().getPrice()) // Lưu giá tại thời điểm mua
                    .build();
            
            order.getItems().add(orderItem);
            
            BigDecimal lineTotal = cartItem.getProduct().getPrice().multiply(new BigDecimal(cartItem.getQuantity()));
            grandTotal = grandTotal.add(lineTotal);
        }

        order.setTotalAmount(grandTotal);
        orderRepository.save(order);

        // Xóa sạch giỏ hàng sau khi mua xong
        cartItemRepository.deleteByCartId(cart.getId());

        return new MessageResponse("Order placed successfully! Order ID: " + order.getId());
    }
    // 4. XÓA SẢN PHẨM KHỎI GIỎ (REMOVE)
    @Transactional
    public MessageResponse removeFromCart(UUID productId) {
        User user = getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        // Tìm item trong list
        CartItem itemToRemove = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not found in cart"));

        // Xóa khỏi list và xóa trong DB
        cart.getItems().remove(itemToRemove);
        cartItemRepository.delete(itemToRemove);

        return new MessageResponse("Item removed from cart");
    }

    // 5. CẬP NHẬT SỐ LƯỢNG (UPDATE QUANTITY)
    @Transactional
    public MessageResponse updateCartItemQuantity(UpdateCartRequest request) {
        User user = getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        CartItem itemToUpdate = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(request.getProductId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Product not found in cart"));

        // Logic thông minh: Nếu số lượng <= 0 thì coi như xóa luôn
        if (request.getQuantity() <= 0) {
            cart.getItems().remove(itemToUpdate);
            cartItemRepository.delete(itemToUpdate);
            return new MessageResponse("Item removed from cart due to zero quantity");
        }

        // Cập nhật số lượng mới
        itemToUpdate.setQuantity(request.getQuantity());
        cartItemRepository.save(itemToUpdate);

        return new MessageResponse("Cart item updated successfully");
    }
}