package com.glowlab.backend.repository;

import com.glowlab.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    // Hàm tìm kiếm "siêu cấp": Tìm theo tên HOẶC lọc theo Brand/SkinType
    // Logic: Nếu tham số truyền vào là NULL thì bỏ qua điều kiện đó (Lấy tất cả)
    @Query(value = """
SELECT *
FROM products p
WHERE (:keyword IS NULL OR p.name ILIKE '%' || :keyword || '%')
AND (:brand IS NULL OR p.brand = :brand)
AND (:skinType IS NULL OR p.skin_type = :skinType)
""", nativeQuery = true)
List<Product> searchProducts(
        @Param("keyword") String keyword,
        @Param("brand") String brand,
        @Param("skinType") String skinType
);
}