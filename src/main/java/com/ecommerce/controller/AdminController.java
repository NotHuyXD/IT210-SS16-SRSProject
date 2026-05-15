package com.ecommerce.controller;

import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private CategoryRepository categoryRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private OrderDetailRepository orderDetailRepo;

    // Ràng buộc khi xóa danh mục
    @PostMapping("/category/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        long productCount = productRepo.countByCategoryId(id);
        if (productCount > 0) {
            // Hiển thị chữ màu đỏ trên View
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục đang có sản phẩm!");
            return "redirect:/admin/categories";
        }
        categoryRepo.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Xóa thành công!");
        return "redirect:/admin/categories";
    }

    // Dashboard Thống kê
    @GetMapping("/dashboard")
    public String viewDashboard(Model model) {
        Double totalRevenue = orderRepo.getTotalRevenue();
        // Lấy top 5 sản phẩm
        var topProducts = orderDetailRepo.getTopSellingProducts(PageRequest.of(0, 5));

        model.addAttribute("totalRevenue", totalRevenue != null ? totalRevenue : 0);
        model.addAttribute("topProducts", topProducts);
        return "admin/dashboard";
    }

    // Dùng GET để hiển thị giao diện Form
    @GetMapping("/add")
    public String showAddForm() {
        // Spring sẽ đi tìm file add-form.html trong thư mục templates
        return "add-form";
    }
}