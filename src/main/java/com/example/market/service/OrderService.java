package com.example.market.service;

import com.example.market.model.*;
import com.example.market.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(List<OrderItemRequest> items) {
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setItems(new ArrayList<>());

        BigDecimal totalPrice = BigDecimal.ZERO;

        for (OrderItemRequest orderItemRequest : items) {
            Product product = productRepository.findById(orderItemRequest.getProductId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Product not found with id: " + orderItemRequest.getProductId()));

            if (product.getStock() < orderItemRequest.getQuantity()) {
                throw new IllegalArgumentException(
                        "Not enough stock for product: " + product.getName() +
                                ". Available: " + product.getStock() + ", requested: " + orderItemRequest.getQuantity());
            }


            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(orderItemRequest.getQuantity());
            orderItem.setPrice(product.getPrice());

            product.setStock(product.getStock() - orderItemRequest.getQuantity());
            productRepository.save(product);

            order.getItems().add(orderItem);

            totalPrice = totalPrice.add(orderItem.getPrice())
                    .multiply(BigDecimal.valueOf(orderItem.getQuantity()));

        }
        order.setTotalPrice(totalPrice);
        return orderRepository.save(order);
    }

    public Optional<Order> getOrderById(Long id){
        return orderRepository.findById(id);
    }

    public List<Order> getAllOrders(){
        return orderRepository.findAll();
    }
}
