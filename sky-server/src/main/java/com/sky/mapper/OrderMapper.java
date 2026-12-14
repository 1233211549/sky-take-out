package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.vo.OrderStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.aspectj.weaver.ast.Or;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

@Mapper
public interface OrderMapper {
    /**
     * 向订单表插入一条订单数据
     *
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 根据订单号查询订单
     *
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     *
     * @param orders
     */
    void update(Orders orders);


    /**
     * 查询订单历史
     *
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> findHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 查询订单列表
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> getOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 查询订单状态为234的总数
     * @return
     */
    @Select("select " +
            "sum(case when status = 2 then 1 else 0 end) as toBeConfirmed, " +
            "sum(case when status = 3 then 1 else 0 end) as confirmed, " +
            "sum(case when status = 4 then 1 else 0 end) as deliveryInProgress " +
            "from orders " +
            "where status in (2, 3, 4)")
    OrderStatisticsVO getStatistic();

    /**
     * 根据id查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 根据状态和时间查询超时订单
     * @param status
     * @param time
     */
    @Select("select * from orders where order_time < #{time} and status = #{status}")
    List<Orders> getOrdersByStatusAndTime(Integer status, LocalDateTime time);

    @Update("update orders set status = #{status}, pay_status = #{payStatus}, checkout_time=#{checkoutTime} where number = #{number}")
    void updateByNum(Orders orders);

    /**
     * 根据条件查询订单营业额
     * @param map
     * @return
     */
    Double getTurnover(HashMap<Object, Object> map);

    /**
     * 根据条件查询订单数量
     * @param map
     * @return
     */
    Integer getOrderCount(HashMap<Object, Object> map);

    /**
     * 根据时间查询Top10商品
     * @param beginTime
     * @param endTime
     * @return
     */
    List<GoodsSalesDTO> getTop10(LocalDateTime beginTime, LocalDateTime endTime);
}
