package org.nu.recommender.repo;

import jakarta.transaction.Transactional;
import org.nu.recommender.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {

    @Modifying @Transactional
    @Query(value = """
  UPDATE product
  SET views = COALESCE(views,0) + 1,
      popularity_score =
          (COALESCE(views,0) + 1)
        + 3*COALESCE(clicks,0)
        + 10*COALESCE(purchases,0)
        + GREATEST(0, 14 - DATEDIFF(CURDATE(), COALESCE(created_at, CURDATE())))
  WHERE id = :id
  """, nativeQuery = true)
    int incViewsAndScore(@Param("id") String id);

    @Modifying @Transactional
    @Query(value = """
  UPDATE product
  SET clicks = COALESCE(clicks,0) + 1,
      popularity_score =
          COALESCE(views,0)
        + 3*(COALESCE(clicks,0) + 1)
        + 10*COALESCE(purchases,0)
        + GREATEST(0, 14 - DATEDIFF(CURDATE(), COALESCE(created_at, CURDATE())))
  WHERE id = :id
  """, nativeQuery = true)
    int incClicksAndScore(@Param("id") String id);

    @Modifying @Transactional
    @Query(value = """
  UPDATE product
  SET purchases = COALESCE(purchases,0) + 1,
      popularity_score =
          COALESCE(views,0)
        + 3*COALESCE(clicks,0)
        + 10*(COALESCE(purchases,0) + 1)
        + GREATEST(0, 14 - DATEDIFF(CURDATE(), COALESCE(created_at, CURDATE())))
  WHERE id = :id
  """, nativeQuery = true)
    int incPurchasesAndScore(@Param("id") String id);


    List<Product> findTop10ByCategoryAndIdNotOrderByPopularityScoreDesc(String category, String id);


    /*Start*/

    @Query(value = """
        SELECT p.*
        FROM product p
        WHERE
          (:category IS NULL OR p.category = :category)
          AND (:color IS NULL OR p.base_color = :color)
          AND (:gender IS NULL OR p.gender = :gender)
          AND (:season IS NULL OR p.season = :season)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (
                :q IS NULL
             OR  :q = ''
             OR  MATCH(p.product_display_name, p.category, p.base_color, p.gender, p.season)
                 AGAINST (:q IN BOOLEAN MODE)
          )
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM product p
        WHERE
          (:category IS NULL OR p.category = :category)
          AND (:color IS NULL OR p.base_color = :color)
          AND (:gender IS NULL OR p.gender = :gender)
          AND (:season IS NULL OR p.season = :season)
          AND (:minPrice IS NULL OR p.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.price <= :maxPrice)
          AND (
                :q IS NULL
             OR  :q = ''
             OR  MATCH(p.product_display_name, p.category, p.base_color, p.gender, p.season)
                 AGAINST (:q IN BOOLEAN MODE)
          )
        """,
            nativeQuery = true)
    Page<Product> searchProducts(
            @Param("q") String q,
            @Param("category") String category,
            @Param("color") String color,
            @Param("gender") String gender,
            @Param("season") String season,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );


    /*Full text search*/

    @Query(value = """
    SELECT p.*,
           MATCH(p.product_display_name, p.category, p.base_color, p.season)
             AGAINST (:q IN BOOLEAN MODE) AS relevance
    FROM product p
    WHERE
      (:category IS NULL OR p.category = :category)
      AND (:color IS NULL OR p.base_color = :color)
      AND (:size IS NULL OR p.size = :size)
      AND (:season IS NULL OR p.season = :season)
      AND (:displayName IS NULL OR p.product_display_name = :displayNwmae)
      AND (:minPrice IS NULL OR p.price >= :minPrice)
      AND (:maxPrice IS NULL OR p.price <= :maxPrice)
      AND (
           :q IS NULL
        OR :q = ''
        OR MATCH(p.product_display_name, p.category, p.base_color, p.season)
             AGAINST (:q IN BOOLEAN MODE)
      )
    ORDER BY
      CASE WHEN :q IS NULL OR :q = '' THEN 0 ELSE relevance END DESC,
      p.popularity_score DESC,
      p.id DESC
    """,
            countQuery = """
    SELECT COUNT(*)
    FROM product p
    WHERE
      (:category IS NULL OR p.category = :category)
      AND (:color IS NULL OR p.base_color = :color)
      AND (:size IS NULL OR p.size = :size)
      AND (:season IS NULL OR p.season = :season)
      AND (:displayName IS NULL OR p.product_display_name = :displayNwmae)
      AND (:minPrice IS NULL OR p.price >= :minPrice)
      AND (:maxPrice IS NULL OR p.price <= :maxPrice)
      AND (
           :q IS NULL
        OR :q = ''
        OR MATCH(p.product_display_name, p.category, p.base_color, p.gender, p.season)
             AGAINST (:q IN BOOLEAN MODE)
      )
    """,
            nativeQuery = true)
    Page<Product> searchFulltext(
            @Param("q") String q,
            @Param("category") String category,
            @Param("color") String color,
            @Param("size") String size,
            @Param("season") String season,
            @Param("product_display_name") String product_display_name,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );


//    New
//
//@Query(value = """
//        SELECT p.*
//        FROM product p
//        WHERE p.id <> :id
//          AND p.category = :category
//          AND (:gender IS NULL OR p.gender = :gender)
//          AND (:season IS NULL OR p.season = :season)
//          /* colour is nice-to-have; keep optional to ensure recall */
//          AND (:color IS NULL OR LOWER(p.base_color) = LOWER(:color))
//        ORDER BY p.id DESC  /* stable, non-popularity order */
//        LIMIT :limit
//        """,
//        nativeQuery = true)
/*List<Product> candidatePoolByAttrs(@Param("id") String id,
                                   @Param("category") String category,
                                   @Param("gender") String gender,
                                   @Param("season") String season,
                                   @Param("color") String color,
                                   @Param("limit") int limit);*/


    @Query(value = """
  SELECT p.*
  FROM product p
  WHERE p.id <> :id
    AND (:category IS NULL OR :category = '' OR LOWER(p.category) = LOWER(:category))
    AND (:gender   IS NULL OR :gender   = '' OR LOWER(p.gender)   = LOWER(:gender))
    AND (:season   IS NULL OR :season   = '' OR LOWER(p.season)   = LOWER(:season))
    AND (:color    IS NULL OR :color    = '' OR LOWER(p.base_color) = LOWER(:color))
  ORDER BY p.id DESC
  """,
            countQuery = """
  SELECT COUNT(*)
  FROM product p
  WHERE p.id <> :id
    AND (:category IS NULL OR :category = '' OR LOWER(p.category) = LOWER(:category))
    AND (:gender   IS NULL OR :gender   = '' OR LOWER(p.gender)   = LOWER(:gender))
    AND (:season   IS NULL OR :season   = '' OR LOWER(p.season)   = LOWER(:season))
    AND (:color    IS NULL OR :color    = '' OR LOWER(p.base_color) = LOWER(:color))
  """,
            nativeQuery = true)
    Page<Product> candidatePoolByAttrs(
            @Param("id") String id,
            @Param("category") String category,
            @Param("gender") String gender,
            @Param("season") String season,
            @Param("color") String color,
            Pageable pageable
    );


    /*@Query(value = """
        SELECT related_id AS relatedId, SUM(cnt) AS c
        FROM product_co_views
        WHERE product_id = :id
        GROUP BY related_id
        """,
            nativeQuery = true)
    List<Object[]> coViews(@Param("id") String id);*/

}
