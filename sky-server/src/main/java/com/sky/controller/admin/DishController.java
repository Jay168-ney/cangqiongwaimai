package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品相关接口")
@Slf4j
public class DishController {
    /**
     * 新增菜品
     * @param dishDTO
     * @return
     */
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;
    @PostMapping
    public Result save(@RequestBody DishDTO dishDTO){
        log.info("新增菜品");
        dishService.save(dishDTO);
        //清理缓存数据
        String keys="Dish_"+dishDTO.getCategoryId();
       cleanCache(keys);
        return Result.success();
    }



    /**
     * 菜品管理分页查询
     */
    @GetMapping("/page")
public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO){
 log.info("菜品管理分页查询:{}",dishPageQueryDTO);
 PageResult pageResult = dishService.pageQuery(dishPageQueryDTO);
        cleanCache("Dish_*");
 return Result.success(pageResult);
    }
    /**
     * 批量删除菜品
     */
    @DeleteMapping
    public Result delete(@RequestParam List<Long> ids){
        log.info("批量删除菜品:{}",ids);
        dishService.delete(ids);
        //清理缓存
        cleanCache("Dish_*");
        return  Result.success();
    }
    /**
     * 根据id查询菜品，菜品回显
     */
    @GetMapping("/{id}")
     public Result<DishVO> getByIdWithFlavor(@PathVariable Long id){
        DishVO dishVO= dishService.getByIdWithFlavor(id);
        cleanCache("Dish_*");
        return  Result.success(dishVO);
    }
    /**
    * 修改菜品
    * */
    @PutMapping
    public Result updateWithFlavor(@RequestBody DishVO dishVO){
       log.info("修改菜单:{}",dishVO);
       dishService.updateWithFlavor(dishVO);
        cleanCache("Dish_*");
       return  Result.success();
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<Dish>> list(Long categoryId){
        List<Dish> list = dishService.list(categoryId);
        cleanCache("Dish_*");
        return Result.success(list);
    }

    /**
     * 菜品起售停售
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("菜品起售停售")
    public Result startOrStop(@PathVariable Integer status, Long id){
        log.info("菜品起售停售：status={}, id={}", status, id);
        dishService.startOrStop(status, id);
        cleanCache("Dish_*");
        return Result.success();
    }

    public void cleanCache(String pattern){
        Set keys =redisTemplate.keys(pattern);
        redisTemplate.delete(keys);
    }
}
