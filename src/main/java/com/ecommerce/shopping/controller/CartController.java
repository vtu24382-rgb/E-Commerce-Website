package com.ecommerce.shopping.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecommerce.shopping.model.CartItem;
import com.ecommerce.shopping.model.Order;
import com.ecommerce.shopping.model.Product;
import com.ecommerce.shopping.model.User;
import com.ecommerce.shopping.service.CartService;
import com.ecommerce.shopping.service.OrderService;
import com.ecommerce.shopping.service.ProductService;
import com.ecommerce.shopping.service.UserService;

import java.util.List;
import java.util.Optional;

@Controller
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping("/cart")
    public String cart(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<CartItem> cartItems = cartService.getUserCart(user.getId());
            double total = cartService.calculateTotal(cartItems);
            int cartCount = cartService.getCartCount(user.getId());
            
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("total", total);
            model.addAttribute("cartCount", cartCount);
        }
        
        model.addAttribute("content", "cart");
        return "layout";
    }
    
    @PostMapping("/cart/add/{productId}")
    public String addToCart(@PathVariable Long productId, 
                           @RequestParam(defaultValue = "1") int quantity,
                           RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        try {
            Optional<User> userOpt = userService.getUserByEmail(email);
            Optional<Product> productOpt = productService.getProductById(productId);
            
            if (userOpt.isPresent() && productOpt.isPresent()) {
                cartService.addToCart(userOpt.get(), productOpt.get(), quantity);
                redirectAttributes.addFlashAttribute("message", "Product added to cart!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add product to cart");
        }
        
        return "redirect:/products";
    }
    
    @PostMapping("/cart/update/{itemId}")
    public String updateCartItem(@PathVariable Long itemId, @RequestParam int quantity) {
        cartService.updateQuantity(itemId, quantity);
        return "redirect:/cart";
    }
    
    @PostMapping("/cart/remove/{itemId}")
    public String removeFromCart(@PathVariable Long itemId) {
        cartService.removeFromCart(itemId);
        return "redirect:/cart";
    }
    
    @GetMapping("/checkout")
    public String checkout(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<CartItem> cartItems = cartService.getUserCart(user.getId());
            
            if (cartItems.isEmpty()) {
                return "redirect:/cart";
            }
            
            double total = cartService.calculateTotal(cartItems);
            model.addAttribute("cartItems", cartItems);
            model.addAttribute("total", total);
            model.addAttribute("user", user);
        }
        
        model.addAttribute("content", "checkout");
        return "layout";
    }
    
    @PostMapping("/checkout/process")
    public String processCheckout(@RequestParam String fullName,
                                 @RequestParam String phone,
                                 @RequestParam String shippingAddress,
                                 @RequestParam String paymentMethod,
                                 RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        try {
            Optional<User> userOpt = userService.getUserByEmail(email);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                
                // Create order
                Order order = orderService.createOrder(user, fullName, phone, shippingAddress, paymentMethod);
                
                redirectAttributes.addFlashAttribute("message", "Order placed successfully! Order ID: " + order.getId());
                return "redirect:/order-confirmation/" + order.getId();
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Order failed: " + e.getMessage());
            return "redirect:/checkout";
        }
        
        return "redirect:/cart";
    }
    
    @GetMapping("/order-confirmation/{orderId}")
    public String orderConfirmation(@PathVariable Long orderId, Model model) {
        Order order = orderService.getOrderById(orderId);
        if (order != null) {
            model.addAttribute("order", order);
        }
        model.addAttribute("content", "order-confirmation");
        return "layout";
    }
    
    @GetMapping("/orders")
    public String myOrders(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            List<Order> orders = orderService.getUserOrders(userOpt.get().getId());
            model.addAttribute("orders", orders);
        }
        
        model.addAttribute("content", "orders");
        return "layout";
    }
}