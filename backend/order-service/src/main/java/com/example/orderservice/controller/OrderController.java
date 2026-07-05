package com.example.orderservice.controller;

import com.example.orderservice.model.Order;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.example.orderservice.model.CartItem;
import com.example.orderservice.repository.CartItemRepository;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @GetMapping("/cart/{username}")
    public List<CartItem> getCart(@PathVariable("username") String username) {
        return cartItemRepository.findByUsername(username);
    }

    @PostMapping("/cart")
    public ResponseEntity<CartItem> addToCart(@RequestBody CartItem item) {
        Optional<CartItem> existingOpt = cartItemRepository.findByUsernameAndProductId(item.getUsername(), item.getProductId());
        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
            return ResponseEntity.ok(cartItemRepository.save(existing));
        } else {
            return ResponseEntity.ok(cartItemRepository.save(item));
        }
    }

    @PutMapping("/cart/update")
    public ResponseEntity<CartItem> updateCartItemQuantity(@RequestBody CartItem item) {
        Optional<CartItem> existingOpt = cartItemRepository.findByUsernameAndProductId(item.getUsername(), item.getProductId());
        if (existingOpt.isPresent()) {
            CartItem existing = existingOpt.get();
            existing.setQuantity(item.getQuantity());
            if (existing.getQuantity() <= 0) {
                cartItemRepository.delete(existing);
                return ResponseEntity.ok(existing);
            }
            return ResponseEntity.ok(cartItemRepository.save(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/cart/{username}/product/{productId}")
    @Transactional
    public ResponseEntity<Void> removeFromCart(@PathVariable("username") String username, @PathVariable("productId") Long productId) {
        cartItemRepository.deleteByUsernameAndProductId(username, productId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/cart/{username}")
    @Transactional
    public ResponseEntity<Void> clearCart(@PathVariable("username") String username) {
        cartItemRepository.deleteByUsername(username);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(@PathVariable("id") Long id, @RequestParam("status") String status) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(status);
                    return ResponseEntity.ok(orderRepository.save(order));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{username}")
    public List<Order> getOrdersByUser(@PathVariable("username") String username) {
        return orderRepository.findByUsername(username);
    }

    @PutMapping("/{id}/pay")
    public ResponseEntity<Order> payOrder(@PathVariable("id") Long id) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus("PAID");
                    return ResponseEntity.ok(orderRepository.save(order));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
