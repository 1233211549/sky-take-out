package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/admin/dish")
@Api(tags = "菜品相关接口")
@Slf4j
public class DishController {
    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 新增菜品接口
     *
     * @param dishDTO
     * @return
     * @throws IOException
     */
    @ApiOperation("新增菜品")
    @PostMapping
    public Result<String> addDish(@RequestBody DishDTO dishDTO) throws IOException {
        dishService.addDishWithFlavor(dishDTO);
        //清除单个缓存
        cleanCache("dish_"+dishDTO.getCategoryId());
        return Result.success();
    }


    /**
     * 分页接口
     *
     * @Param dishPageQueryDTO
     * return
     */
    @ApiOperation("菜品分页")
    @GetMapping("/page")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        PageResult pageResult = dishService.pageHelper(dishPageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 批量删除菜品接口
     *
     * @param ids
     * @return
     */
    @ApiOperation("批量删除菜品")
    @DeleteMapping
    public Result<String> deleteDish(@RequestParam List<Long> ids) {
        dishService.deleteBatches(ids);
        //清除所有缓存
        cleanCache("dish_*");
        return Result.success();
    }

    @ApiOperation("通过id获取具体菜品")
    @GetMapping("/{id}")
    public Result<DishVO> editDish(@PathVariable Long id) {
        DishVO dishVO = dishService.editDish(id);
        return Result.success(dishVO);
    }

    @ApiOperation("编辑菜品")
    @PutMapping
    public Result<String> updateDish(@RequestBody DishDTO dishDTO) {
        dishService.updateDishWithFlavor(dishDTO);
        //清除所有缓存
        cleanCache("dish_*");
        return Result.success();
    }

    @ApiOperation("根据分类id获取菜品列表接口")
    @GetMapping("/list")
    public Result<List<DishVO>> getListByCategoryId(Long categoryId){
        List<DishVO> dishVOList = dishService.getListByCategoryId(categoryId);
        return Result.success(dishVOList);
    }
    @ApiOperation("更改菜品状态接口")
    @PostMapping("/status/{status}")
    public Result<String> updateStatus(@PathVariable Integer status,Long id){
        dishService.updateStatus(status,id);
        //清除所有缓存
        cleanCache("dish_*");
        return Result.success();
    }
    //删除redis缓存
    private void cleanCache(String key){
        val o = redisTemplate.keys(key);
        redisTemplate.delete(o);
    }
}
