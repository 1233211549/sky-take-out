package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@Api("商家管理店铺接口")
@RestController("adminshopcontroller")
@RequestMapping("/admin/shop")
public class ShopController {
    public static final String key ="shopStatus";

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 设置店铺的营业状态
     * @param status
     * @return
     */
    @PutMapping("{status}")
    public Result<String> setStatus(@PathVariable Integer status){
        redisTemplate.opsForValue().set(key,status);//将店铺的营业状态存入redis
        return Result.success();
    }

    /**
     * 管理员获取店铺的营业状态
     * @return
     */
    @ApiOperation("管理员获取店铺的营业状态")
    @GetMapping("/status")
    public Result<Integer> getStatus(){
        Integer status = (Integer) redisTemplate.opsForValue().get(key);
        return Result.success(status);
    }
}
