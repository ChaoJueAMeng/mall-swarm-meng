package com.macro.mall.portal.dto;

import lombok.Data;

@Data
public class OrderCreateParam {
    private Long productId;
    private String productName;
    private Integer productPrice;
    private Integer quantity;
}
