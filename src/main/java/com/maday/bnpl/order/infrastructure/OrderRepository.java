package com.maday.bnpl.order.infrastructure;

import com.maday.bnpl.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
