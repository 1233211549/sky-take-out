package com.sky.controller.admin;

import com.sky.dto.CategoryDTO;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/setmeal")
@Slf4j
@Api(tags = "套餐管理接口")
public class MealController {

    @Autowired
    private SetmealService setmealService;

    @ApiOperation("分页查询套餐接口")
    @GetMapping("/page")
    public Result<PageResult> page(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageResult result = setmealService.pagehelper(setmealPageQueryDTO);
        return  Result.success(result);
    }

    /**
     * 新增套餐接口
     * @param setmealDTO
     * @return
     */
    @ApiOperation("新增套餐接口")
    @PostMapping
    @CacheEvict(cacheNames = "setmeal",key = "#setmealDTO.categoryId")
    public Result<String> addMeal(@RequestBody SetmealDTO setmealDTO) {
        setmealService.addSetmeal(setmealDTO);
        return Result.success();
    }
    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @ApiOperation("根据id查询套餐接口")
    @GetMapping("/{id}")
    public Result<SetmealDTO> getById(@PathVariable Long id) {
        SetmealDTO setmealDTO = setmealService.getById(id);
        return Result.success(setmealDTO);
    }
    /**
     * 修改套餐
     */
    @ApiOperation("修改套餐接口")
    @PutMapping()
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result<String> updateMeal(@RequestBody SetmealDTO setmealDTO) {
            setmealService.updateSetmeal(setmealDTO);
        return Result.success();
    }

    /**
     * 批量删除套餐
     * @param ids
     * @return
     */
    @ApiOperation("批量删除套餐接口")
    @DeleteMapping()
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result<String> delete(@RequestParam List<Long> ids) {
        setmealService.deleteSetmealByIds(ids);
        return Result.success();
    }

    /**
     * 修改套餐状态接口
     * @param status
     * @return
     */
    @ApiOperation("修改套餐状态接口")
    @PostMapping("/status/{status}")
    @CacheEvict(cacheNames = "setmeal",allEntries = true)
    public Result<String> updateStatus(@PathVariable Integer status,Long id) {
        setmealService.updateStatus(status,id);
        return Result.success();
    }
}
