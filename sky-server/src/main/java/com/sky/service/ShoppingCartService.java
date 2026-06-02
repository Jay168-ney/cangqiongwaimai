package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;

import java.util.List;

public interface ShoppingCartService {

    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    Result<List<ShoppingCart>> showShoppingCart();

    void clean();

    void sub(ShoppingCartDTO shoppingCartDTO);
}
