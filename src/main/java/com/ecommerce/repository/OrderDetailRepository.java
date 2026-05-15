package com.ecommerce.repository;

import com.ecommerce.entity.OrderDetail;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    // Custom Query cho Dashboard: Top 5 sản phẩm bán chạy nhất
    @Query("SELECT od.product, SUM(od.quantity) as totalQty FROM OrderDetail od GROUP BY od.product ORDER BY totalQty DESC")
    List<Object[]> getTopSellingProducts(Pageable pageable);
}
