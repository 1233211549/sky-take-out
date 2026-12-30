package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@Api("用户访问店铺营业状态接口")
@RestController("usershopcontroller")
@RequestMapping("/user/shop")
public class ShopController {
    public static final String key ="shopStatus";

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 用户获取店铺的营业状态
     * @return
     */
    @GetMapping("/status")
    @ApiOperation("用户获取店铺的营业状态")
    public Result<Integer> getStatus(){
        Integer status = (Integer) redisTemplate.opsForValue().get(key);
        return Result.success(status);
    }
}
