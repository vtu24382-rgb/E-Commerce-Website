package com.ecommerce.shopping.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.shopping.model.*;
import com.ecommerce.shopping.repository.OrderRepository;
import com.ecommerce.shopping.repository.ProductRepository;

import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Transactional
    public Order createOrder(User user, String fullName, String phoneNumber, 
                            String shippingAddress, String paymentMethod) {
        
        List<CartItem> cartItems = cartService.getUserCart(user.getId());
        
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Check stock
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw new RuntimeException("Insufficient stock for " + product.getName());
            }
        }
        
        double total = cartService.calculateTotal(cartItems);
        
        Order order = new Order();
        order.setUser(user);
        order.setFullName(fullName);
        order.setPhoneNumber(phoneNumber);
        order.setShippingAddress(shippingAddress);
        order.setPaymentMethod(paymentMethod);
        order.setTotalAmount(total);
        order.setStatus("PENDING");
        
        Order savedOrder = orderRepository.save(order);
        
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(savedOrder, cartItem.getProduct(), cartItem.getQuantity());
            savedOrder.getOrderItems().add(orderItem);
            
            // Update stock
            Product product = cartItem.getProduct();
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }
        
        Order finalOrder = orderRepository.save(savedOrder);
        cartService.clearCart(user.getId());
        
        return finalOrder;
    }
    
    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }
    
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }
}