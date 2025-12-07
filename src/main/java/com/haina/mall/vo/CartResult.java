package com.haina.mall.vo;

import lombok.Data;

import java.util.List;

@Data
public class CartResult {
    private int itemsTotal;
    private int priceTotal;
    private List<CartVo> voList;
}
