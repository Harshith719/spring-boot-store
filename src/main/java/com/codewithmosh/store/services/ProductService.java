package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.Category;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.entities.User;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import com.codewithmosh.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@AllArgsConstructor
public class ProductService {
    private ProductRepository  productRepository;
    private CategoryRepository categoryRepository;
    private UserRepository userRepository;

    @Transactional
    public void createProductWithCategory(){
        //create category
        Category category = Category
                .builder()
                .name("c1")
                .build();
        //create product
        Product product = Product
                .builder()
                .name("p1")
                .price(BigDecimal.valueOf(120))
                .description("description")
                .build();

        //attach
        category.addProduct(product);
        productRepository.save(product);

    }

    //create product for an existing category
    @Transactional
    public void createProduct(){
        Category category = categoryRepository.findById((byte) 7).orElseThrow(() -> new RuntimeException("Category not found"));
        Product product = Product
                .builder()
                .name("pnew")
                .price(BigDecimal.valueOf(124))
                .description("new Product")
                .build();

        category.addProduct(product);
        productRepository.save(product);
    }

    //add products to a user's wishlist
    @Transactional
    public void addProductToWishlist(){
        User user = userRepository.findById(2).orElseThrow(() -> new RuntimeException("User not found"));
        List<Product> products = productRepository.findAll();
        user.addProducts(products);
    }

    public void deleteProduct() {
        productRepository.deleteById(7L);
    }

    public void testQuery(){
        List<Product> productsByRange = productRepository.findProductsByRange(BigDecimal.valueOf(1), BigDecimal.valueOf(12));
    }
}
