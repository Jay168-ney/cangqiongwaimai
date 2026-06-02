package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {
    List<ShoppingCart> list(ShoppingCart shoppingCart);

    @Update("update shopping_cart set number = #{number} where id = #{id}")
    void update(ShoppingCart cart);
@Insert("insert into shopping_cart (name, image, dish_flavor, number, amount, dish_id, setmeal_id, create_time, user_id) values (#{name}, #{image}, #{dishFlavor}, #{number}, #{amount}, #{dishId}, #{setmealId}, #{createTime}, #{userId})")
    void insert(ShoppingCart shoppingCart);
@Delete("delete from shopping_cart where user_id = #{userId}")
    void delete(ShoppingCart shoppingCart);

@Delete("delete from shopping_cart where user_id = #{userId}")
    void deleteByUserId(Long userId);

    /**
     * 批量插入购物车数据
     *
     * @param shoppingCartList
     */
    void insertBatch(List<ShoppingCart> shoppingCartList);
}
