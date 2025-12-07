package com.haina.mall.controller;

import com.haina.mall.constant.PageConstant;
import com.haina.mall.constant.SessionConstant;
import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.CarouselMapper;
import com.haina.mall.dao.CartItemMapper;
import com.haina.mall.dao.GoodsInfoMapper;
import com.haina.mall.dto.SearchDTO;
import com.haina.mall.model.Carousel;
import com.haina.mall.model.CartItem;
import com.haina.mall.model.GoodsInfo;
import com.haina.mall.model.User;
import com.haina.mall.result.R;
import com.haina.mall.service.GoodsService;
import com.haina.mall.util.SessionUtil;
import com.haina.mall.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@Slf4j
public class GoodsController {
    @Resource
    private CarouselMapper carouselMapper;
    @Resource
    private GoodsService goodsService;
    @Resource
    private CartItemMapper cartItemMapper;
    @Autowired
    private GoodsInfoMapper goodsInfoMapper;

    /**
     * 跳转首页
     * @param model
     * @return
     */
    @GetMapping({"/index", "/"})
    public String index(Model model){
        List<Carousel> carousels = carouselMapper.selectCarousel();
        //查询热销商品，热销商品的类型是3，在数据库设计时就已经确定好了
        List<GoodsInfo> hotGoodsList = goodsService.selectIndexGoods(3, 4);
        List<GoodsInfo> newGoodsList = goodsService.selectIndexGoods(4, 5);
        List<GoodsInfo> recommendGoodsList = goodsService.selectIndexGoods(5, 10);
        List<CategoryVo> categoryVoList = goodsService.indexCategory();

        model.addAttribute("carouselList",carousels);
        model.addAttribute("hotGoodsList",hotGoodsList);
        model.addAttribute("newGoodsList",newGoodsList);
        model.addAttribute("recommendGoodsList",recommendGoodsList);
        model.addAttribute("categorys",categoryVoList);
        return "mall/index";
    }

    @GetMapping("search")
    public String search(SearchDTO searchDTO,
                         Model model){
        int offset = (searchDTO.getPage() - 1) * PageConstant.GOODS_INFO_PAGE_COUNT;
        List<GoodsInfo> infos = goodsInfoMapper.search(searchDTO, offset, PageConstant.GOODS_INFO_PAGE_COUNT);
        int count = goodsInfoMapper.selectCountByKeyword(searchDTO.getKeyword());
//        int totalPage = (count + 9) / PageConstant.GOODS_INFO_PAGE_COUNT;
        PageResult pr = new PageResult();
        pr.setTotalPage(2);
        pr.setList(infos);
        model.addAttribute("pageResult",pr);
        model.addAttribute("orderBy", searchDTO.getOrderBy());
        model.addAttribute("keyword",searchDTO.getKeyword());
        model.addAttribute("goodsCategoryId",searchDTO.getGoodsCategoryId());

        return "mall/search";
    }

    /**
     * 商品详情页
     * @param id
     * @param model
     * @return
     */
    @GetMapping("goodsDetail/{id}")
    public String detail(@PathVariable("id") int id, Model model){
        GoodsInfo goodsInfo = goodsService.selectById(id);
        model.addAttribute("goodsDetail",goodsInfo);
        return "mall/detail";
    }

    /**
     * RequestBody注解用来接收页面传递过来的json类型的参数
     * ResponseBody用来给页面返回json类型的数据
     * @param cartItem
     * @param session
     * @return
     */
    @PostMapping("/shop-cart")
    @ResponseBody
    public R shopCart(@RequestBody CartItem cartItem, HttpSession session){
        User user = SessionUtil.getUserSession(session);
        goodsService.addShopCart(cartItem, user);
        //更新页面购物车的数量
        Integer count = (Integer) session.getAttribute(SessionConstant.SHOP_CART_SESSION);
        session.setAttribute(SessionConstant.SHOP_CART_SESSION,count+1);
        return R.ok();
    }

    @GetMapping("/shop-cart")
    public String myShoppingCart(HttpSession session, Model model){
        User user = SessionUtil.getUserSession(session);

        CartResult cartResult = goodsService.cartList(user.getId());

        model.addAttribute("myShoppingCartItems",cartResult.getVoList());
        model.addAttribute("itemsTotal",cartResult.getItemsTotal());
        model.addAttribute("priceTotal",cartResult.getPriceTotal());
        return "mall/cart";
    }

    @GetMapping("/deleteCart")
    @ResponseBody
    public R deleteCart(Integer id,HttpSession session){
        CartItem item = new CartItem();
        item.setId(id);
        item.setIsDeleted(StatusConstant.ENABLE);
        //逻辑删除，实际就是修改一下is_deleted字段的值
        Integer count = SessionUtil.getShopCartCountSession(session);
        session.setAttribute(SessionConstant.SHOP_CART_SESSION,count-1);
        cartItemMapper.updateByPrimaryKeySelective(item);
        return R.ok();
    }

    @PutMapping("/updateCartCount")
    @ResponseBody
    public R updateCartCount(@RequestBody CartItem item){
        cartItemMapper.updateByPrimaryKeySelective(item);
        return R.ok();
    }
}
