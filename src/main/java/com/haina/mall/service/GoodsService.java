package com.haina.mall.service;

import com.haina.mall.constant.StatusConstant;
import com.haina.mall.dao.*;
import com.haina.mall.model.*;
import com.haina.mall.util.DateUtil;
import com.haina.mall.vo.CartResult;
import com.haina.mall.vo.CartVo;
import com.haina.mall.vo.CategoryVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class GoodsService {
    @Resource
    private IndexConfigMapper indexConfigMapper;
    @Resource
    private CarouselMapper carouselMapper;
    @Resource
    private GoodsInfoMapper goodsInfoMapper;
    @Resource
    private CategoryMapper categoryMapper;
    @Resource
    private CartItemMapper cartItemMapper;

    public GoodsInfo selectById(int id){
        return goodsInfoMapper.selectByPrimaryKey(id);
    }

    /**
     *
     * @param type
     * @param count
     * @return
     */
    public List<GoodsInfo> selectIndexGoods(int type, int count){
        //定义一个集合，用来保存用来返回的商品数据
        List<GoodsInfo> goodsInfoList = new ArrayList<>();

        List<IndexConfig> indexConfigList = indexConfigMapper.selectByType(type,count);

        for (IndexConfig indexConfig : indexConfigList) {
            GoodsInfo info = goodsInfoMapper.selectByPrimaryKey(indexConfig.getGoodsId());
            goodsInfoList.add(info);
        }
        return goodsInfoList;
    }

    /**
     * 用来查询首页三级分类列表的方法
     * @return 一级分类的集合
     */
    public List<CategoryVo> indexCategory(){
        List<Category> firstCategories = categoryMapper.selectByParentId(0, 9);
        List<CategoryVo> voListFirst = new ArrayList<>();
        //遍历一级分类的列表，给每一个一级分类去查找它对应的二级分类列表
        for(Category firstCategory : firstCategories){
            List<Category> secondCategories = categoryMapper.selectByParentId(firstCategory.getId(), 100);
            //遍历二级分类的列表，给每一个二级分类去查找它对应的三级分类列表
            List<CategoryVo> voListSecond = new ArrayList<>();
            for(Category secondCategory : secondCategories){
                List<Category> thirdCategories = categoryMapper.selectByParentId(secondCategory.getId(), 100);
                List<CategoryVo> voListThird = new ArrayList<>();
                for(Category thirdCategory : thirdCategories){
                    voListThird.add(toCategoryVo(thirdCategory));
                }
                CategoryVo voSecond = toCategoryVo(secondCategory);
                voSecond.setSecondCategory(voListThird);
                voListSecond.add(voSecond);
            }
            CategoryVo voFirst = toCategoryVo(firstCategory);
            voFirst.setSecondCategory(voListSecond);
            voListFirst.add(voFirst);
        }
        return voListFirst;
    }

    /**
     * 查询当前用户所有的购物车数据
     * 遍历购物车数据的集合，根据购物车里的商品id，查询商品的信息，组装成vo对象
     * @param userId
     * @return
     */
    public CartResult cartList(Integer userId){
        //查询当前用户所有的购物车数据
        List<CartItem> items = cartItemMapper.selectByUserId(userId);
        List<CartVo> voList = new ArrayList<>();
        int priceTotal = 0;
        int itemsTotal = 0;
        //遍历购物车数据的集合，根据购物车里的商品id，查询商品的信息，组装成vo对象
        for (CartItem item : items) {
            GoodsInfo goodsInfo = goodsInfoMapper.selectByPrimaryKey(item.getGoodsId());
            CartVo vo = new CartVo();
            vo.setGoodsId(goodsInfo.getId());
            vo.setGoodsCoverImg(goodsInfo.getGoodsCoverImg());
            vo.setGoodsName(goodsInfo.getGoodsName());
            vo.setSellingPrice(goodsInfo.getSellingPrice());
            vo.setCartItemId(item.getId());
            vo.setGoodsCount(item.getGoodsCount());
            itemsTotal = itemsTotal + item.getGoodsCount();
            priceTotal = priceTotal + goodsInfo.getSellingPrice() * item.getGoodsCount();
            voList.add(vo);
        }
        CartResult cartResult = new CartResult();
        cartResult.setItemsTotal(itemsTotal);
        cartResult.setPriceTotal(priceTotal);
        cartResult.setVoList(voList);
        return cartResult;
    }

    /**
     * 将category转换成vo类型
     * @param c
     * @return
     */
    public CategoryVo toCategoryVo(Category c){
        CategoryVo vo = new CategoryVo();
        vo.setCategoryId(c.getId());
        vo.setCategoryName(c.getCategoryName());
        return vo;
    }

    /**
     * 添加一条购物车数据
     * @param cartItem
     * @param user
     */
    public void addShopCart(CartItem cartItem, User user){
        CartItem tmp = cartItemMapper.selectByUidAndGid(user.getId(), cartItem.getGoodsId());
        //如果用户已经添加过该商品，则只需要更新这件商品在购物车中的数量即可
        if(tmp != null){
            tmp.setGoodsCount(tmp.getGoodsCount()+1);
            cartItemMapper.updateByPrimaryKey(tmp);
            return;
        }
        cartItem.setUserId(user.getId());
        cartItem.setCreateTime(DateUtil.now());
        cartItem.setUpdateTime(DateUtil.now());
        cartItem.setIsDeleted(StatusConstant.DISABLE);
        cartItemMapper.insert(cartItem);
    }


}
