package com.jfct.order.service;

import com.jfct.order.Order;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {

    Order createOrder(Long userId,Long productId);
}
