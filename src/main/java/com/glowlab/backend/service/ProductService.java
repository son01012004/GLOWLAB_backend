package com.glowlab.backend.service;

import com.glowlab.backend.dto.response.ProductResponse;
import com.glowlab.backend.entity.Product;
import com.glowlab.backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // 1. Lấy tất cả sản phẩm
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // 2. Lấy chi tiết 1 sản phẩm
    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDTO(product);
    }

    // Helper map Entity -> DTO
    private ProductResponse mapToDTO(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .brand(product.getBrand())
                .price(product.getPrice())
                .description(product.getDescription())
                .imageUrl(product.getImageUrl())
                .ratingAvg(product.getRatingAvg())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : "Uncategorized")
                .ingredients(product.getIngredients().stream().map(ing -> 
                    ProductResponse.IngredientDTO.builder()
                        .name(ing.getName())
                        .functionTag(ing.getFunctionTag())
                        .riskLevel(ing.getRiskLevel())
                        .build()
                ).collect(java.util.stream.Collectors.toList()))
                .build();
    }
    public List<ProductResponse> searchProducts(String keyword, String brand, String skinType) {

    if (keyword != null && !keyword.isBlank()) {
        keyword = keyword.toLowerCase();
    } else {
        keyword = null;
    }

    List<Product> products = productRepository.searchProducts(keyword, brand, skinType);

    return products.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
}
}