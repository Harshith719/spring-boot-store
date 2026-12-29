package com.codewithmosh.store.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "cart")
public class Cart {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "date_created")
    private LocalDate dateCreated;

    @OneToMany(mappedBy = "cart",fetch = FetchType.EAGER,  cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CartItem> cartItems = new LinkedHashSet<>();

    public BigDecimal getTotalPrice() {
        return cartItems.stream().map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addToCart(CartItem item){
        this.cartItems.add(item);
        item.setCart(this);
    }


    public void removeFromCart(Long productId) {
        CartItem cartItem = getItem(productId);
        if (cartItem != null) {
            this.cartItems.remove(cartItem);
        }
    }

    public void clearCart() {
        this.cartItems.clear();
    }

    public CartItem getItem(Long productId) {
        return this.getCartItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId)).findFirst().orElse(null);
    }

    public CartItem addItem(Product product, Integer quantity) {
        CartItem cartItem = getItem(product.getId());

        if(cartItem == null){
            cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);

            addToCart(cartItem);
        }else{
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItem.setProduct(product);
        }

        return cartItem;
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
}