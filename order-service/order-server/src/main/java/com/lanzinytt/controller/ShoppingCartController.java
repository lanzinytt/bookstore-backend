package com.lanzinytt.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lanzinytt.context.BaseContext;
import com.lanzinytt.entity.ShoppingCart;
import com.lanzinytt.result.Result;
import com.lanzinytt.service.ShoppingCartService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@RestController
@RequestMapping("/shopping-cart")
@Slf4j
@Tag(name = "购物车管理")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    @PostMapping("/add")
    @Operation(summary = "添加商品到购物车")
    public Result<Void> addToCart(@RequestBody ShoppingCart shoppingCart) {
        Long customerId = BaseContext.getCurrentId();
        shoppingCart.setCustomerId(customerId);
        log.info("用户 {} 添加商品到购物车:{}", customerId, shoppingCart);
        shoppingCartService.addToCart(shoppingCart);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据购物车ID查询")
    public Result<ShoppingCart> getById(@PathVariable("id") Long id) {
        log.info("查询购物车项:{}", id);
        return Result.success(shoppingCartService.getById(id));
    }

    @PutMapping("/update")
    @Operation(summary = "更新购物车项（修改数量）")
    public Result<Void> update(@RequestBody ShoppingCart shoppingCart) {
        log.info("更新购物车项:{}", shoppingCart);
        shoppingCartService.update(shoppingCart);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除购物车项")
    public Result<Void> removeFromCart(@PathVariable("id") Long id) {
        log.info("删除购物车项:{}", id);
        shoppingCartService.removeFromCart(id);
        return Result.success();
    }

    @GetMapping("/list")
    @Operation(summary = "获取当前用户购物车列表")
    public Result<List<ShoppingCart>> getCustomerCart() {
        Long customerId = BaseContext.getCurrentId();
        log.info("查询用户 {} 的购物车", customerId);
        return Result.success(shoppingCartService.getCustomerCart(customerId));
    }

    @PostMapping("/clear")
    @Operation(summary = "清空当前用户购物车")
    public Result<Void> clearCart() {
        Long customerId = BaseContext.getCurrentId();
        log.info("清空用户 {} 的购物车", customerId);
        shoppingCartService.clearCart(customerId);
        return Result.success();
    }
}
