package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

public interface ShoppingCartService {
    /**
     * 添加购物车
     * @param shoppingCartDTO
     */
    void add(ShoppingCartDTO shoppingCartDTO);

    /**
     * 查找购物车列表
     */
    List<ShoppingCart> showShopping();

    /**
     * 清空购物车
     */
    void cleanShoppingCart();

    /**
     * 减少购物车数量
     * @param shoppingCartDTO
     */
    void reduce(ShoppingCartDTO shoppingCartDTO);

}
