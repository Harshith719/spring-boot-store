package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.AddItemToCartRequest;
import com.codewithmosh.store.dtos.CartDto;
import com.codewithmosh.store.dtos.CartItemDto;
import com.codewithmosh.store.dtos.UpdateCartRequest;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.exceptions.ProductNotFoundException;
import com.codewithmosh.store.services.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.UUID;

//import com.codewithmosh.store.repositories.CartItemRepository;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/carts")
@Tag(name = "Cart", description = "Cart endpoints")
public class CartController {

    private final CartService cartService;

    @PostMapping
    @Operation(summary = "Creates a Cart")
    public ResponseEntity<?> createCart(UriComponentsBuilder uriBuilder){
        //DTO returns - id, items[], totalPrice
        CartDto cartDto = cartService.createCart();
        UriComponents uriComponents = uriBuilder.path("/api/carts/{id}").buildAndExpand(cartDto.getId());

        return ResponseEntity.created(uriComponents.toUri()).body(cartDto);
    }


    @PostMapping("/{cartId}/items")
    public ResponseEntity<?> addProductToCart(@PathVariable(name = "cartId") UUID cartId, @RequestBody AddItemToCartRequest request){
        CartItemDto cartItemDto = cartService.addProductToCart(cartId, request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(cartItemDto);
    }

    @GetMapping("/{cartId}")
    @Transactional
    public ResponseEntity<?> getCart(@PathVariable(name = "cartId") UUID cartId){
        CartDto cartDto = cartService.getCart(cartId);

        return ResponseEntity.ok(cartDto);
    }

    //update cart item
    // /carts/{cartId}/items/{productId}
    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<?> updateCartItem(@PathVariable("cartId")  UUID cartId, @PathVariable("productId") Long productId, @Valid @RequestBody UpdateCartRequest request){
        CartItemDto cartItemDto = cartService.updateCartItem(cartId, productId, request.getQuantity());
        return ResponseEntity.ok(cartItemDto);
    }


    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<?> deleteCartItem(@PathVariable(name = "cartId") UUID cartId, @PathVariable("productId") Long productId){
        cartService.deleteCartItem(cartId, productId);

        return ResponseEntity.noContent().build();
    }

    // clear cart
    @DeleteMapping("/{cartId}/items")
    @Transactional
    public ResponseEntity<?> clearCart(@PathVariable(name = "cartId") UUID cartId){

        cartService.clearCart(cartId);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(CartNotFoundException.class)
    public ResponseEntity<?> handleCartNotFoundException(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Cart not found"));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<?> handleProductNotFoundException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Product not found in the cart."));
    }
}
