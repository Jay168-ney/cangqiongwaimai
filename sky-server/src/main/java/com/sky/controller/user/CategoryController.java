package com.sky.controller.user;

import com.sky.entity.Category;
import com.sky.result.Result;
import com.sky.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController("userCategoryController")
@RequestMapping("/user/category")
@Api(tags = "C端-分类接口")
@Slf4j
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询分类
     * @param type
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("查询分类")
    public Result<List<Category>> list(Integer type) {
        log.info("========== 查询分类接口被调用 ==========");
        log.info("接收到的type参数: {}", type);
        log.info("type是否为null: {}", type == null);
        
        List<Category> list = categoryService.list(type);
        
        log.info("查询到分类数量: {}", list.size());
        if (list.isEmpty()) {
            log.warn("警告：查询结果为空！请检查数据库中是否有status=1的分类数据");
        } else {
            log.info("查询到的分类列表: {}", list);
        }
        log.info("========================================");
        
        return Result.success(list);
    }
}
