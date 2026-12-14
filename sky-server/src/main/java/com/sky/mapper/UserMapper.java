package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;

@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     * @param openId
     * @return
     */
    @Select("select * from user where openid =#{openId}")
    User getUserByOpenId(String openId);

    /**
     * 根据主键id查询用户
     * @param id
     * @return
     */
    @Select("select * from user where id = #{id}")
    User getById(Long id);


    /**
     * 插入用户信息
     * @param user
     */
    void insertUser(User user);

    /**
     * 根据条件统计用户数量
     * @param map
     * @return
     */
    Integer getUserCounts(HashMap<Object, Object> map);
}
