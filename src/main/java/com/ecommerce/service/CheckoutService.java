package com.ecommerce.service;

import com.ecommerce.dto.CartItem;
import com.ecommerce.entity.*;
import com.ecommerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutService {

    @Autowired private ProductRepository productRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private OrderDetailRepository orderDetailRepo;

    // BẮT BUỘC SỬ DỤNG TRANSACTION: Hủy bỏ toàn bộ nếu có bất kỳ Exception nào
    @Transactional(rollbackFor = Exception.class)
    public void processCheckout(String customerName, String address, List<CartItem> cart) throws Exception {

        // 1. Lưu Order (Tạo mã đơn)
        Order order = new Order();
        order.setCustomerName(customerName);
        order.setAddress(address);
        order.setOrderDate(LocalDateTime.now());
        order = orderRepo.save(order);

        double totalAmount = 0;

        for (CartItem item : cart) {
            Product p = productRepo.findById(item.getProductId())
                    .orElseThrow(() -> new Exception("Không tìm thấy sản phẩm!"));

            // BẪY LỖI: Kiểm tra tồn kho
            if (p.getStock() < item.getQuantity()) {
                // Exception này sẽ lập tức kích hoạt ROLLBACK
                throw new Exception("Sản phẩm " + p.getName() + " không đủ số lượng!");
            }

            // 2. Trừ tồn kho và Cập nhật Product
            p.setStock(p.getStock() - item.getQuantity());
            productRepo.save(p);

            // 3. Chuyển dữ liệu sang OrderDetail
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(p);
            detail.setQuantity(item.getQuantity());
            detail.setPrice(p.getPrice());
            orderDetailRepo.save(detail);

            totalAmount += p.getPrice() * item.getQuantity();
        }

        order.setTotalAmount(totalAmount);
        orderRepo.save(order);
    }
}