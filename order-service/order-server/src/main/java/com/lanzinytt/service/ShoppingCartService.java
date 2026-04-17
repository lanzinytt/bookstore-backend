package com.lanzinytt.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lanzinytt.entity.ShoppingCart;
import java.util.List;

public interface ShoppingCartService {

    /**
     * 添加商品到购物车
     */
    void addToCart(ShoppingCart shoppingCart);

    /**
     * 根据ID获取购物车项
     */
    ShoppingCart getById(Long id);

    /**
     * 更新购物车项（修改数量）
     */
    void update(ShoppingCart shoppingCart);

    /**
     * 删除购物车项
     */
    void removeFromCart(Long id);

    /**
     * 获取客户的全部购物车
     */
    List<ShoppingCart> getCustomerCart(Long customerId);

    /**
     * 清空客户购物车
     */
    void clearCart(Long customerId);

    /**
     * 获取购物车项（客户+商品唯一性）
     */
    ShoppingCart getCartItem(Long customerId, Long bookId);

    /**
     * 同步购物车到数据库（脏数据处理）
     */
    void syncCartToDB(Long customerId, java.util.Map<String, Integer> cartData);
}
