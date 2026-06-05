package com.maday.bnpl.payment.application;

import com.maday.bnpl.common.dto.OrderDTO;


public interface OrderClient {
    OrderDTO getOrderById(Long orderId);

}
