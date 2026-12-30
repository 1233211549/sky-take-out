package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.annotation.Autofill;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.DishVO;
import com.sky.vo.SetmealVO;
import lombok.val;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SetmealServiceImpl implements SetmealService {
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    /**
     * 新增套餐
     *
     * @param setmealDTO
     */
    @Override
    public void addSetmeal(SetmealDTO setmealDTO) {
        //获取setmeal本身
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        //获取setmealDish套餐关联菜品
        SetmealDish setmealDish = new SetmealDish();
        BeanUtils.copyProperties(setmealDTO, setmealDish);
        //将对应数据全都插入
        setmealMapper.insertSetmeal(setmeal);
        //获取套餐主键,并将套餐主键插入setmealDish中
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish1 -> {
            setmealDish1.setSetmealId(setmeal.getId());
        });
        setmealDishMapper.insertsetmealDish(setmealDishes);
    }


    /**
     * 分页查询
     *
     * @param setmealPageQueryDTO
     */
    @Override
    public PageResult pagehelper(SetmealPageQueryDTO setmealPageQueryDTO) {
        //分页limit语句自动插入
        PageHelper.startPage(setmealPageQueryDTO.getPage(), setmealPageQueryDTO.getPageSize());
        Page<SetmealVO> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        return new PageResult(page.getTotal(), page.getResult());
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    @Override
    public SetmealDTO getById(Long id) {
        //需要查询套餐本身与套餐关联的菜品
        Setmeal setmeal = setmealMapper.getById(id);
        val setmealDTO = new SetmealDTO();
        BeanUtils.copyProperties(setmeal, setmealDTO);
        List<SetmealDish> setmealDishes = setmealMapper.getsetmealDishesById(id);
        //将数据拼接返回
        setmealDTO.setSetmealDishes(setmealDishes);
        return setmealDTO;
    }

    /**
     * 修改套餐
     *
     * @param setmealDTO
     */
    @Override
    public void updateSetmeal(SetmealDTO setmealDTO) {
        //copy属性
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);
        //修改套餐本身
        setmealMapper.updateSetmeal(setmeal);
        //修改套餐关联菜品
        //先将原来的删除
        setmealDishMapper.deletemealDishById(setmeal);
        //获取setmealid
        Long setmealId = setmeal.getId();
        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> {
            setmealDish.setSetmealId(setmealId);
        });
        //插入新的关联菜品
        setmealDishMapper.insertsetmealDish(setmealDishes);
    }

    /**
     * 批量删除套餐
     *
     * @param id
     */
    @Override
    public void deleteSetmealByIds(List<Long> id) {
        //删除套餐
        setmealMapper.deleteByids(id);
        //删除套餐关联的菜品
        setmealDishMapper.deletemealDIshBymeadIds(id);
    }

    /**
     * 根据id修改套餐状态
     *
     * @param status
     * @param id
     */
    @Override
    public void updateStatus(Integer status, Long id) {
        setmealMapper.updateStatus(status, id);
    }
    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    public List<Setmeal> list(Setmeal setmeal) {
        List<Setmeal> list = setmealMapper.list(setmeal);
        return list;
    }

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    public List<DishItemVO> getDishItemById(Long id) {
        return setmealMapper.getDishItemBySetmealId(id);
    }
}
