package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private DishFlavor dishFlavor;
    @Override
    public void save(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);
        //向口味表插入数据
        List<DishFlavor>flavors = dishDTO.getFlavors();
        Long dishId = dish.getId();
        if(flavors != null && flavors.size() > 0){
            dishFlavor.setDishId(dishId);
        }
        //向口味表插入n条数据
        dishFlavorMapper.insert(flavors);
    }
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper .startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }
    @Override
    public void delete(List<Long> ids){
  for (Long id : ids){
      Dish dish = dishMapper.getById(id);
      if(dish.getStatus() == 1){
          throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
      }
  }
  List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishId(ids);
  if(setmealIds != null && setmealIds.size() > 0){
      throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
  }
  for(Long id : ids){
  dishMapper.deleteById(id);
  dishFlavorMapper.deleteByDishId(id);
  }
    }

    @Override
      public DishVO getByIdWithFlavor(Long id){
        Dish dish = dishMapper.getById(id);
        DishVO dishVO=new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        List<DishFlavor> byFlavor = dishFlavorMapper.getByFlavor(id);
        dishVO.setFlavors(byFlavor);
        return dishVO;

    }

    @Override
    public void updateWithFlavor(DishVO dishVO) {
        //修改菜单
        dishMapper.updateWithFlavor(dishVO);


        //删除菜单口味
dishFlavorMapper.deleteByDishId(dishVO.getId());


        //重新加入口味
  List<DishFlavor>flavors=dishVO.getFlavors();
  if(flavors != null && flavors.size() > 0){
      flavors.forEach(dishFlavor -> dishFlavor.setDishId(dishVO.getId()));
  }
  dishFlavorMapper.insert(flavors);

    }
    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getByFlavor(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(1) // StatusConstant.ENABLE
                .build();
        return dishMapper.list(dish);
    }

    /**
     * 菜品起售停售
     * @param status
     * @param id
     */
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        // 使用 MyBatis 的动态 SQL 更新，只更新 status 字段
        dishMapper.update(dish);
    }

}
