package com.glowlab.backend.repository;

import com.glowlab.backend.entity.ProductSkinScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductSkinScoreRepository extends JpaRepository<ProductSkinScore, ProductSkinScore.ProductSkinScoreId> {

    // Query tìm Top sản phẩm phù hợp nhất cho loại da cụ thể, lọc theo Category
    @Query("SELECT pss FROM ProductSkinScore pss " +
           "JOIN FETCH pss.product p " +
           "WHERE pss.id.skinType = :skinType " +
           "AND p.category.name = :categoryName " +
           "ORDER BY pss.score DESC")
    List<ProductSkinScore> findTopProductBySkinTypeAndCategory(
            @Param("skinType") String skinType, 
            @Param("categoryName") String categoryName);
}