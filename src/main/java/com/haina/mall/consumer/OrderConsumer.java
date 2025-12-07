package com.haina.mall.consumer;

import com.haina.mall.dao.GoodsInfoMapper;
import com.haina.mall.dao.OrderItemMapper;
import com.haina.mall.dao.OrderMapper;
import com.haina.mall.model.GoodsInfo;
import com.haina.mall.model.Order;
import com.haina.mall.model.OrderItem;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@RocketMQMessageListener(topic = "order-timeout-topic", consumerGroup = "order-timeout-Group")
public class OrderConsumer implements RocketMQListener<String> {
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private GoodsInfoMapper goodsInfoMapper;

    @Override
    public void onMessage(String message) {

        /*1.根据订单号查询订单信息
        2.判断订单状态已支付则直接跳过
        3.查询订单里的商品信息和数量
        4.把占用的库存还原到商品表里
        5.把订单状态改成超时关闭*/

        Order order = orderMapper.selectByOrderNo(message);
        if(order.getOrderStatus() != 0){
            return;
        }
        System.out.println(message + "订单超时未支付，正在还原库存");
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());
        for (OrderItem item : orderItems) {
            GoodsInfo info = goodsInfoMapper.selectByPrimaryKey(item.getGoodsId());
            info.setStockNum(info.getStockNum() + item.getGoodsCount());
            goodsInfoMapper.updateByPrimaryKey(info);
        }
        order.setOrderStatus(-2);
        orderMapper.updateByPrimaryKey(order);
        System.out.println(message + "订单因超时未支付已被关闭");
    }
}
