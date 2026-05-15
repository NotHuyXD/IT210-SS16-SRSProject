package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Custom Query cho Dashboard: Tính tổng doanh thu
    @Query("SELECT SUM(o.totalAmount) FROM Order o")
    Double getTotalRevenue();
}
