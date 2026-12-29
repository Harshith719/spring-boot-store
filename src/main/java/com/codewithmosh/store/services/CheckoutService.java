package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.CheckoutRequest;
import com.codewithmosh.store.dtos.CheckoutResponse;
import com.codewithmosh.store.dtos.PaymentSession;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.exceptions.CartEmptyException;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CartRepository cartRepository;
    private final AuthService authService;
    private final OrderRepository orderRepository;
    private final CartService cartService;

    private final PaymentGateway paymentGateway;

    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        var cart = cartRepository.getCartWithItems(request.getCartId());
        //take the cart and process them
        if (cart == null) {
            throw new CartNotFoundException();
        }

        if (cart.isEmpty()) {
            throw new CartEmptyException();
        }

        //create order entities
        Order order = Order.fromCart(cart, authService.getCurrentUser());
        orderRepository.save(order);

        PaymentSession session = paymentGateway.checkout(order);
        order.setRazorpayOrderId(session.getProviderOrderId());
        orderRepository.save(order);
        cartService.clearCart(request.getCartId());

        return new CheckoutResponse(
                order.getId(),
                session.getClientData().get("keyId"),
                session.getProviderOrderId(),
                order.getTotalPrice(),
                session.getCurrency()
        );
    }
}
