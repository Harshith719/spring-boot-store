package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.OrderDto;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.exceptions.OrderNotFoundException;
import com.codewithmosh.store.mappers.OrderMapper;
import com.codewithmosh.store.repositories.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final AuthService authService;
    private final OrderMapper orderMapper;

    public List<OrderDto> getAllOrdersOfUser(){
        List<Order> orders = orderRepository.getOrdersByCustomer(authService.getCurrentUser().getId());
        return orders.stream().map(orderMapper::toOrderDto).toList();
    }

    public OrderDto getOrder(Long orderId) {
        Order order = orderRepository.getOrderWithItems(orderId).orElse(null);
        if(order == null){
            //throw new OrderNotFoundException();
            throw new OrderNotFoundException();
        }

        if(!order.isPlacedBy(authService.getCurrentUser())) {
            throw new AccessDeniedException("Order doesn't belong to the User");
        }

        return orderMapper.toOrderDto(order);
    }
}
