package com.codewithmosh.store.repositories;


import com.codewithmosh.store.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>{

    //find products whose price are in a given range and sort by name

    @Query("select p from Product p JOIN p.category where p.price between :min and :max order by p.name")
    List<Product> findProductsByRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    //@Query(value = "SELECT * FROM products WHERE PRICE BETWEEN :min AND :max", nativeQuery = true)
//    @Query("""
//            SELECT p
//            FROM Product p
//            WHERE p.price
//            BETWEEN :min AND :max
//    """)
//    List<Product> findProductsByRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

//    @Query(value = """
//            SELECT p
//            FROM Product p
//            WHERE p.price
//            BETWEEN :min and :max
//            ORDER BY p.name
//    """)
    @Procedure(value = "findProductByPrice")
    List<Product> findByPriceBetweenOrderByName(BigDecimal min, BigDecimal max);


    @Modifying
    @Query("""
            UPDATE Product p SET p.price = :price WHERE p.category.id = :categoryId
            """)
    void updateProductPriceByCategory(@Param("price") BigDecimal price, @Param("categoryId") Byte categoryId);

    @EntityGraph(attributePaths = "category")
    List<Product> findByCategoryId(Byte categoryId);

    @Query("SELECT p FROM Product p JOIN FETCH p.category")
    List<Product> findAllWithCategory();
}