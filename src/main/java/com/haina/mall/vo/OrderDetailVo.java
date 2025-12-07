package com.haina.mall.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderDetailVo {
    private String orderNo;

    private int orderStatus;

    private String orderStatusString;

    private int totalPrice;

    private Date createTime;

    private String userAddress;

    private String payTypeString;

    private List<OrderItemVo> orderItemVOS;

}
