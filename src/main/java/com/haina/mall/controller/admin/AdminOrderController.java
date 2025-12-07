package com.haina.mall.controller.admin;

import com.haina.mall.dao.OrderItemMapper;
import com.haina.mall.dao.OrderMapper;
import com.haina.mall.model.Order;
import com.haina.mall.model.OrderItem;
import com.haina.mall.result.R;
import com.haina.mall.util.DateUtil;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminOrderController {

    @Resource
    private OrderItemMapper orderItemMapper;

    @Resource
    private OrderMapper orderMapper;

    @GetMapping("/orders")
    public String view(){
        return "admin/mall_order";
    }

    @GetMapping("/orders/list")
    @ResponseBody
    public PageResult list(int page, int limit){
        int offset = (page - 1) * limit;
        List<Order> orderList = orderMapper.selectByPage(offset, limit);
        int count = orderMapper.selectCount();
        return PageResult.ok(page, limit, count, orderList);
    }

    @PostMapping("/orders/update")
    @ResponseBody
    public R update(@RequestBody Order order){
        order.setUpdateTime(DateUtil.now());
        orderMapper.updateByPrimaryKeySelective(order);
        return R.ok();
    }

    @PostMapping("/orders/check/{status}")
    @ResponseBody
    public R check(@RequestBody List<Integer> ids, @PathVariable("status") int status){
        for (Integer id : ids) {
            Order order = new Order();
            order.setId(id);
            order.setOrderStatus(status);
            order.setUpdateTime(DateUtil.now());
            orderMapper.updateByPrimaryKeySelective(order);
        }
        return R.ok();
    }

    @GetMapping("/order/items/{orderId}")
    @ResponseBody
    public R orderItems(@PathVariable("orderId") int orderId){
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(orderId);
        return R.ok(orderItems);
    }



}
