package com.haina.mall.controller;

import com.haina.mall.constant.PageConstant;
import com.haina.mall.constant.SessionConstant;
import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.OrderItemMapper;
import com.haina.mall.dao.OrderMapper;
import com.haina.mall.model.Order;
import com.haina.mall.model.OrderItem;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.service.GoodsService;
import com.haina.mall.service.OrderService;
import com.haina.mall.util.DateUtil;
import com.haina.mall.util.SessionUtil;
import com.haina.mall.vo.CartResult;
import com.haina.mall.vo.OrderDetailVo;
import com.haina.mall.vo.OrderItemVo;
import com.haina.mall.vo.PageResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class OrderController {
    @Resource
    private GoodsService goodsService;
    @Resource
    private OrderService orderService;
    @Resource
    private OrderMapper orderMapper;
    @Resource
    private OrderItemMapper orderItemMapper;

    /**
     * @param model
     * @param session
     * @return
     */
    @GetMapping("/orderSettle")
    public String orderSettle(Model model, HttpSession session) {
        User user = SessionUtil.getUserSession(session);
        CartResult cr = goodsService.cartList(user.getId());

        model.addAttribute("myShoppingCartItems", cr.getVoList());
        model.addAttribute("priceTotal", cr.getPriceTotal());
        return "mall/order-settle";
    }

    /**
     * 创建订单
     *
     * @param session
     * @param model
     * @return
     */
    @GetMapping("createOrder")
    public String createOrder(HttpSession session, Model model) {
        User user = SessionUtil.getUserSession(session);
        Map<String, Object> map = orderService.creatOrder(user);

        //下完单后，购物车的数据都删除了，所以session的数量也得改成0
        session.setAttribute(SessionConstant.SHOP_CART_SESSION, 0);
        model.addAttribute("orderNo", map.get("orderNo"));
        model.addAttribute("totalPrice", map.get("totalPrice"));

        return "mall/pay-select";
    }

    /**
     * 跳转到支付页面
     *
     * @param orderNo
     * @param payType
     * @param model
     * @return
     */
    @GetMapping("payPage")
    public String payPage(String orderNo, int payType, Model model) {

        Order order = orderService.getOrderByOrderNo(orderNo);

        model.addAttribute("totalPrice", order.getTotalPrice());
        model.addAttribute("orderNo", orderNo);

        if (payType == 1) {
            return "mall/alipay";
        } else if (payType == 2) {
            return "mall/wxpay";
        }
        return "redirect:/index";
    }

    /**
     * 支付成功
     *
     * @param payType
     * @param orderNo
     * @return
     */
    @GetMapping("paySuccess")
    @ResponseBody
    public R paySuccess(Integer payType, String orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        order.setPayType(payType);
        order.setPayStatus(1);
        order.setPayTime(DateUtil.now());
        order.setOrderStatus(1);
        order.setUpdateTime(DateUtil.now());
        orderMapper.updateByPrimaryKey(order);
        return R.ok();
    }

    /**
     * 订单详情页
     *
     * @param orderNo
     * @param model
     * @return
     */
    @GetMapping("order/{orderNo}")
    public String orderDetail(@PathVariable("orderNo") String orderNo, Model model) {
        Order order = orderMapper.selectByOrderNo(orderNo);

        //根据订单id，查询它关联的订单子表的数据
        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(order.getId());

        OrderDetailVo vo = merge(order, orderItems);

        model.addAttribute("orderDetailVO", vo);
        //把订单表的数据和订单子表的数据关联到一起，封装成vo对象传递给页面
        return "mall/order-detail";
    }

    @GetMapping("myOrder")
    public String myOrder(@RequestParam(defaultValue = "1") int page,
                          HttpSession session, Model model) {
        User user = SessionUtil.getUserSession(session);
        //分页读取用户订单信息
        int offset = (page - 1) * PageConstant.ORDER_PAGE_COUNT;
        List<Order> orders = orderMapper.selectByUserId(user.getId(), offset, PageConstant.ORDER_PAGE_COUNT);
        List<OrderDetailVo> list = new ArrayList<>();
        for (Order o : orders) {
            List<OrderItem> items = orderItemMapper.selectByOrderId(o.getId());
            OrderDetailVo vo = merge(o,items);
            list.add(vo);
        }
        int count = orderMapper.selectCountByUserId(user.getId());
        int totalPage = (count+9) / PageConstant.ORDER_PAGE_COUNT;
        PageResult pr = new PageResult();
        pr.setCurrPage(page);
        pr.setTotalPage(totalPage);
        pr.setList(list);
        model.addAttribute("orderPageResult",pr);

        return "mall/my-orders";
    }


    /**
     * 将order转换成vo类型
     * @param o
     * @param list
     * @return
     */
    private OrderDetailVo merge(Order o, List<OrderItem> list) {
        OrderDetailVo vo = new OrderDetailVo();
        List<OrderItemVo> oiVos = new ArrayList<>();
        vo.setOrderNo(o.getOrderNo());
        vo.setOrderStatus(o.getOrderStatus());
        vo.setCreateTime(o.getCreateTime());
        vo.setUserAddress(o.getUserAddress());
        vo.setTotalPrice(o.getTotalPrice());
        vo.setOrderStatusString(orderStatusString(o.getOrderStatus()));
        vo.setPayTypeString(payTypeString(o.getPayType()));
        for (OrderItem oi : list) {
            OrderItemVo oiVo = new OrderItemVo();
            oiVo.setGoodsId(oi.getGoodsId());
            oiVo.setGoodsName(oi.getGoodsName());
            oiVo.setGoodsCount(oi.getGoodsCount());
            oiVo.setGoodsCoverImg(oi.getGoodsCoverImg());
            oiVo.setSellingPrice(oiVo.getSellingPrice());
            oiVo.setCreateTime(oi.getCreateTime());
            oiVos.add(oiVo);
        }

        vo.setOrderItemVOS(oiVos);
        return vo;
    }

    private String orderStatusString(int status) {
        switch (status) {
            case 0:
                return StatusConstant.ORDER_STATUS_STRING_0;
            case 1:
                return StatusConstant.ORDER_STATUS_STRING_1;
            case 2:
                return StatusConstant.ORDER_STATUS_STRING_2;
            case 3:
                return StatusConstant.ORDER_STATUS_STRING_3;
            case 4:
                return StatusConstant.ORDER_STATUS_STRING_4;
            case -1:
                return StatusConstant.ORDER_STATUS_STRING__1;
            case -2:
                return StatusConstant.ORDER_STATUS_STRING__2;
            case -3:
                return StatusConstant.ORDER_STATUS_STRING__3;
        }
        return "";
    }

    private String payTypeString(int type) {
        if (type == 1) {
            return StatusConstant.PAY_TYPE_STRING_1;
        } else if (type == 2) {
            return StatusConstant.PAY_TYPE_STRING_2;
        }
        return "";
    }
}
