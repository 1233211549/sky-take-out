package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.MealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import lombok.val;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class shoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private DishMapper dishMapper;

    /**
     * 添加购物车
     *
     * @param shoppingCartDTO
     */
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {
        //判断购物车中是否已经存在该菜品
        val shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        List<ShoppingCart> list = shoppingCartMapper.list(shoppingCart);
        //如果已经存在，则更新数量
        if (list != null && list.size() > 0) {
            val shoppingCart1 = list.get(0);
            shoppingCart1.setNumber(shoppingCart1.getNumber() + 1);
            shoppingCartMapper.updateNum(shoppingCart1);
            return;
        }
        //不存在就添加该菜品
        //判断添加的是菜品还是套餐
        val dishId = shoppingCart.getDishId();
        val setmealId = shoppingCart.getSetmealId();
        if (dishId != null) { //添加菜品
            val dish = dishMapper.selectById(dishId);
            shoppingCart.setAmount(dish.getPrice());
            shoppingCart.setName(dish.getName());
            shoppingCart.setImage(dish.getImage());
        } else { //添加套餐
            val byId = setmealMapper.getById(setmealId);
            shoppingCart.setAmount(byId.getPrice());
            shoppingCart.setName(byId.getName());
            shoppingCart.setImage(byId.getImage());
        }
        shoppingCart.setCreateTime(LocalDateTime.now());
        shoppingCart.setNumber(1);
        //插入购物车
        shoppingCartMapper.insert(shoppingCart);
    }

    /**
     * 显示购物车
     *
     * @return
     */
    @Override
    public List<ShoppingCart> showShopping() {
        val build = ShoppingCart.builder().userId(BaseContext.getCurrentId()).build();
        return shoppingCartMapper.list(build);
    }

    /**
     * 清空购物车
     *
     * @return
     */
    @Override
    public void cleanShoppingCart() {
        shoppingCartMapper.cleanShoppingCart(BaseContext.getCurrentId());
    }

    /**
     * 减少购物车数量
     *
     * @param shoppingCartDTO
     */
    @Override
    public void reduce(ShoppingCartDTO shoppingCartDTO) {
        //根据用户id和菜品id或套餐id和菜品口味查询购物车
        val shoppingCart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO, shoppingCart);
        shoppingCart.setUserId(BaseContext.getCurrentId());
        val list = shoppingCartMapper.list(shoppingCart);
        //获取购物车
        val shoppingCart1 = list.get(0);
        //如果数量大于1，则减少数量
        if (shoppingCart1.getNumber() > 1) {
            shoppingCart1.setNumber(shoppingCart1.getNumber() - 1);
            shoppingCartMapper.updateNum(shoppingCart1);
        }
        //如果数量等于1则删除该菜品或套餐
        else if (shoppingCart1.getNumber() == 1) {
            shoppingCartMapper.deleteById(shoppingCart1);
        }
    }

}
