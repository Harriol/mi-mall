package com.haina.mall.service;

import com.haina.mall.constant.MessageConstant;
import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.CartItemMapper;
import com.haina.mall.dao.GoodsInfoMapper;
import com.haina.mall.dao.OrderItemMapper;
import com.haina.mall.dao.OrderMapper;
import com.haina.mall.model.*;
import com.haina.mall.util.DateUtil;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private CartItemMapper cartItemMapper;
    @Resource
    private GoodsInfoMapper goodsInfoMapper;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public Order getOrderByOrderNo(String orderNo){
        Order order = orderMapper.selectByOrderNo(orderNo);
        return order;
    }


    /**
     * 方法上增加Transactional注解，可以给该方法开启事务管理功能
     * 事务管理功能可以让该方法的sql语句操作，要么都成功，要么都失败
     * @param user
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> creatOrder(User user) {
        //生成订单主表的数据
        Order order = new Order();
        String orderNo = System.currentTimeMillis() + "";
        order.setOrderNo(orderNo);
        order.setUserId(user.getId());
        order.setTotalPrice(1);
        order.setPayStatus(0);
        order.setPayType(0);
        order.setOrderStatus(0);
        order.setExtraInfo("");
        order.setUserName(user.getNickName());
        order.setUserPhone(user.getLoginName());
        order.setUserAddress(user.getAddress());
        order.setIsDeleted(StatusConstant.DISABLE);
        order.setCreateTime(DateUtil.now());
        order.setUpdateTime(DateUtil.now());
        //把数据插入到数据库中
        orderMapper.insert(order);
        //查询当前用户购物车里的数据
        List<CartItem> items = cartItemMapper.selectByUserId(user.getId());
        int totalPrice = 0;

        for (CartItem item : items) {
            //查询商品信息
            GoodsInfo info = goodsInfoMapper.selectByPrimaryKey(item.getGoodsId());
            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setGoodsId(item.getGoodsId());
            oi.setGoodsName(info.getGoodsName());
            oi.setGoodsCoverImg(info.getGoodsCoverImg());
            oi.setSellingPrice(info.getSellingPrice());
            oi.setGoodsCount(item.getGoodsCount());
            oi.setCreateTime(DateUtil.now());

            //判断库存是否足够
            if (item.getGoodsCount() > info.getStockNum()) {
                throw new RuntimeException(info.getGoodsName() + MessageConstant.STOCK_EXCEPTION);
            }
            info.setStockNum(info.getStockNum() - item.getGoodsCount());
            goodsInfoMapper.updateByPrimaryKey(info);

            orderItemMapper.insert(oi);
            totalPrice = totalPrice + info.getSellingPrice() * item.getGoodsCount();
            //删除购物车数据
            item.setIsDeleted(1);
            cartItemMapper.updateByPrimaryKey(item);
        }
        order.setTotalPrice(totalPrice);
        orderMapper.updateByPrimaryKey(order);

        //订单创建成功，向消息队列里发送一条消息，来处理超时未支付的逻辑
        Message<String> msg = MessageBuilder.withPayload(orderNo).build();
        String topic = "order-timeout-topic";
        rocketMQTemplate.syncSend(topic, msg, 3000, 5);

        Map<String,Object> map = new HashMap<>();
        map.put("orderNo",orderNo);
        map.put("totalPrice",totalPrice);
        return map;
    }

}
