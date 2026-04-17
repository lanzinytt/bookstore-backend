package com.lanzinytt.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lanzinytt.entity.ShoppingCart;
import com.lanzinytt.exception.BaseException;
import com.lanzinytt.mapper.ShoppingCartMapper;
import com.lanzinytt.service.ShoppingCartService;
import com.lanzinytt.feign.BookFeignClient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private BookFeignClient bookFeignClient;

    @Override
    public void addToCart(ShoppingCart shoppingCart) {
        if (shoppingCart.getCustomerId() == null) {
            throw new BaseException("客户ID不能为空");
        }
        if (shoppingCart.getBookId() == null) {
            throw new BaseException("图书ID不能为空");
        }
        if (shoppingCart.getQuantity() == null || shoppingCart.getQuantity() <= 0) {
            throw new BaseException("购买数量必须大于0");
        }

        // 验证图书是否存在
        try {
            bookFeignClient.queryBook(shoppingCart.getBookId());
        } catch (Exception e) {
            throw new BaseException("图书不存在");
        }

        // 检查购物车中是否已存在该商品
        ShoppingCart existing = getCartItem(shoppingCart.getCustomerId(), shoppingCart.getBookId());
        if (existing != null) {
            // 如果已存在，更新数量
            existing.setQuantity(existing.getQuantity() + shoppingCart.getQuantity());
            shoppingCartMapper.updateById(existing);
        } else {
            // 新增购物车项
            if (shoppingCartMapper.insert(shoppingCart) <= 0) {
                throw new BaseException("添加购物车失败");
            }
        }
    }

    @Override
    public ShoppingCart getById(Long id) {
        ShoppingCart shoppingCart = shoppingCartMapper.selectById(id);
        if (shoppingCart == null) {
            throw new BaseException("购物车项不存在");
        }
        return shoppingCart;
    }

    @Override
    public void update(ShoppingCart shoppingCart) {
        if (shoppingCart.getId() == null) {
            throw new BaseException("购物车ID不能为空");
        }
        if (shoppingCart.getQuantity() == null || shoppingCart.getQuantity() <= 0) {
            throw new BaseException("购买数量必须大于0");
        }

        ShoppingCart existing = getById(shoppingCart.getId());
        existing.setQuantity(shoppingCart.getQuantity());
        
        if (shoppingCartMapper.updateById(existing) <= 0) {
            throw new BaseException("更新购物车失败");
        }
    }

    @Override
    public void removeFromCart(Long id) {
        ShoppingCart shoppingCart = getById(id);
        if (shoppingCartMapper.deleteById(id) <= 0) {
            throw new BaseException("删除购物车项失败");
        }
    }

    @Override
    public List<ShoppingCart> getCustomerCart(Long customerId) {
        if (customerId == null) {
            throw new BaseException("客户ID不能为空");
        }

        LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShoppingCart::getCustomerId, customerId);
        return shoppingCartMapper.selectList(queryWrapper);
    }

    @Override
    public void clearCart(Long customerId) {
        if (customerId == null) {
            throw new BaseException("客户ID不能为空");
        }

        LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShoppingCart::getCustomerId, customerId);
        shoppingCartMapper.delete(queryWrapper);
    }

    @Override
    public ShoppingCart getCartItem(Long customerId, Long bookId) {
        LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShoppingCart::getCustomerId, customerId)
                   .eq(ShoppingCart::getBookId, bookId);
        return shoppingCartMapper.selectOne(queryWrapper);
    }

    @Override
    public void syncCartToDB(Long customerId, Map<String, Integer> cartData) {
        if (customerId == null) {
            throw new BaseException("客户ID不能为空");
        }

        // 清空该客户的购物车
        clearCart(customerId);

        // 重新插入Redis中的购物车数据
        cartData.forEach((bookIdStr, quantity) -> {
            Long bookId = Long.parseLong(bookIdStr.replace("book_", ""));
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .customerId(customerId)
                    .bookId(bookId)
                    .quantity(quantity)
                    .lastSyncTime(LocalDateTime.now())
                    .build();
            shoppingCartMapper.insert(shoppingCart);
        });
    }
}
