package com.example.demo.dto;

import lombok.Data;
import java.util.List;

@Data
public class OrderDto {
    private Long userId;
    private String shippingAddress;
    private String paymentMethod;
    private List<OrderItemDto> items;
}

