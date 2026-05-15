package com.ecommerce.controller;

import com.ecommerce.dto.CartItem;
import com.ecommerce.service.CheckoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired private CheckoutService checkoutService;

    // Thêm vào giỏ hàng Session
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId, @RequestParam Integer quantity, HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("CART");
        if (cart == null) cart = new ArrayList<>();

        cart.add(new CartItem(productId, quantity));
        session.setAttribute("CART", cart);
        return "redirect:/cart";
    }

    // Xác nhận đặt hàng (POST)
    @PostMapping("/checkout")
    public String checkout(@RequestParam String customerName, @RequestParam String address,
                           HttpSession session, RedirectAttributes redirectAttributes) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("CART");

        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        try {
            // Gọi hàm Transaction
            checkoutService.processCheckout(customerName, address, cart);
            session.removeAttribute("CART"); // Xóa giỏ sau khi mua thành công
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công!");
            return "redirect:/"; // Về trang chủ
        } catch (Exception e) {
            // Bắt lỗi Rollback kho và đá về giỏ hàng
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }
}