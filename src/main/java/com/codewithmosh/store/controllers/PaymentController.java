package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.ErrorDto;
import com.codewithmosh.store.dtos.PaymentDto;
import com.codewithmosh.store.dtos.PaymentResult;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.OrderStatus;
import com.codewithmosh.store.entities.PaymentStatus;
import com.codewithmosh.store.exceptions.OrderNotFoundException;
import com.codewithmosh.store.exceptions.PaymentException;
import com.codewithmosh.store.repositories.OrderRepository;
import com.codewithmosh.store.services.AuthService;
import com.codewithmosh.store.services.PaymentGateway;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.naming.AuthenticationException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {
    private final OrderRepository orderRepository;
    private final AuthService authService;

    private final PaymentGateway paymentGateway;

    @PostMapping("/verify")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<?> verifyPayment(@RequestBody @Valid PaymentDto paymentDto) {

        Order order = orderRepository.findById(paymentDto.getOrderId()).orElseThrow(OrderNotFoundException::new);
        if(!order.isPlacedBy(authService.getCurrentUser())) {
            throw new AccessDeniedException("You are not allowed to perform this action");
        }

        boolean status = paymentGateway.verify(order.getRazorpayOrderId(), paymentDto.getRazorpayPaymentId(), paymentDto.getRazorpaySignature());
        if (status) {
            if (order.getStatus() == OrderStatus.PENDING) {
                int rowUpdate = orderRepository.updateOrderToPaid(order.getRazorpayOrderId());
            }else if(order.getStatus() != OrderStatus.PAID) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            return ResponseEntity.ok().build();
        }else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/webhook")
    @Transactional(rollbackFor = Exception.class)
        public ResponseEntity<?> paymentWebhook(@RequestHeader(name = "X-Razorpay-Signature", required = false) String signature, @RequestBody String payload) throws RazorpayException, AuthenticationException {
        if (signature == null || signature.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        PaymentResult paymentResult = paymentGateway.parseWebhook(payload, signature);
        if(paymentResult == null){
            return ResponseEntity.ok().build();
        }
        if(paymentResult.getStatus() == PaymentStatus.PAID){
            int rows = orderRepository.updateOrderToPaid(paymentResult.getProviderOrderId());
        }

        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<?> handleOrderNotFoundException(OrderNotFoundException ex) {
        return new ResponseEntity<>(new ErrorDto(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleOrderNotFoundException(BadCredentialsException ex) {
        return new ResponseEntity<>(new ErrorDto(ex.getMessage()), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDeniedException(AccessDeniedException ex) {
        return new ResponseEntity<>(new ErrorDto(ex.getMessage()), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<?> handleRazorpayException(PaymentException ex) {
        return new ResponseEntity<>(new ErrorDto(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }
}
