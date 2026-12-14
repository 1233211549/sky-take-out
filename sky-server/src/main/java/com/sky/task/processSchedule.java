package com.sky.task;


import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
/**
 * 定时任务类
 */
public class processSchedule {

    @Autowired
    private OrderMapper orderMapper;
    // 如果订单超时未支付则取消订单，每分钟执行一次
    @Scheduled(cron = "0 * * * * ?")
    public void cancelOrderByTime() {
        val time = LocalDateTime.now().minusMinutes(15);
        val orders = orderMapper.getOrdersByStatusAndTime(Orders.PENDING_PAYMENT, time);//获取超时订单
        for (Orders order : orders){ //修改订单
            order.setCancelReason("订单超时，自动取消");
            order.setStatus(Orders.CANCELLED);
            order.setCancelTime(LocalDateTime.now());
            orderMapper.update(order);
        }
    }
    // 每天凌晨检查未送达的订单，改成完成
    @Scheduled(cron = "0 0 1 * * ?")
    public void completeOrder() {
        val time = LocalDateTime.now().minusHours(1);//获取0点时间
        val orders = orderMapper.getOrdersByStatusAndTime(Orders.DELIVERY_IN_PROGRESS, time);//获取未送达订单
        for (Orders order : orders){ //修改订单
            order.setDeliveryTime(LocalDateTime.now());
            order.setStatus(Orders.COMPLETED);//修改订单状态为完成
            orderMapper.update(order);
        }
    }
}
