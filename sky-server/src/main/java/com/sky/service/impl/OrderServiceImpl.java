package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.*;
import com.sky.entity.*;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.result.PageResult;
import com.sky.service.OrderService;
import com.sky.utils.SearchHttpAK;
import com.sky.utils.WeChatPayUtil;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import com.sky.websocket.WebSocketServer;
import io.swagger.models.auth.In;
import lombok.val;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WeChatPayUtil weChatPayUtil;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 用户下单
     *
     * @param ordersDTO
     * @return
     */
    @Override
    @Transactional
    public OrderSubmitVO submit(OrdersDTO ordersDTO) throws Exception {
        // 判断用户地址信息是非为空
        val byId = addressBookMapper.getById(ordersDTO.getAddressBookId());
        if (byId == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //获取用户地址
        val location = SearchHttpAK.getLocation(byId.getDetail());
        if (location == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //判断用户地址与商家地址是否距离过远
        if (SearchHttpAK.getDistance(location)){
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
        }
        //获取用户id
        val currentId = BaseContext.getCurrentId();
        // 判断购物车是否为空
        val shoppingCart = new ShoppingCart();
        shoppingCart.setUserId(currentId);
        val list = shoppingCartMapper.list(shoppingCart);
        if (list == null || list.size() == 0) {
            throw new AddressBookBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        // 向订单表插入一条数据
        val orders = new Orders();
        BeanUtils.copyProperties(ordersDTO, orders);
        // 设置属性
        orders.setOrderTime(LocalDateTime.now());
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setPhone(byId.getPhone());
        orders.setConsignee(byId.getConsignee());
        orders.setUserId(currentId);
        //查询地址并添加
        AddressBook addressBook = addressBookMapper.getById(ordersDTO.getAddressBookId());
        orders.setAddress(addressBook.getDetail());
        orderMapper.insert(orders);
        // 向订单明细表插入多条数据
        val orderDetails = new ArrayList<OrderDetail>();
        for (ShoppingCart orderDetail1 : list){
            val orderDetail = new OrderDetail();// 订单明细对象
            BeanUtils.copyProperties(orderDetail1, orderDetail);
            orderDetail.setOrderId(orders.getId()); // 设置订单ID
            orderDetails.add(orderDetail);
        }
            orderDetailMapper.insertBatch(orderDetails); //批量插入订单明细
        // 清空购物车
        shoppingCartMapper.cleanShoppingCart(currentId);
        //封装数据返回
        val build = OrderSubmitVO.builder()
                .orderAmount(ordersDTO.getAmount())
                .orderNumber(orders.getNumber())
                .orderTime(orders.getOrderTime())
                .id(orders.getId())
                .build();
        return build;
    }


    /**
     * 订单支付
     *
     * @param ordersPaymentDTO
     * @return
     */
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) throws Exception {
        OrderPaymentVO vo = new OrderPaymentVO();
        paySuccess(ordersPaymentDTO.getOrderNumber());
        return vo;
    }

    /**
     * 支付成功，修改订单状态
     *
     * @param outTradeNo
     */
    public void paySuccess(String outTradeNo) {

        // 根据订单号查询订单
//        Orders ordersDB = orderMapper.getByNumber(outTradeNo);

        // 根据订单id更新订单的状态、支付方式、支付状态、结账时间
        Orders orders = Orders.builder()
                .number(outTradeNo)
                .status(Orders.TO_BE_CONFIRMED)
                .payStatus(Orders.PAID)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.updateByNum(orders);
        val map = new HashMap<>();
        map.put("type",1);
        map.put("orderId",orders.getId());
        map.put("content","订单号"+outTradeNo);
        val jsonString = JSON.toJSONString(map);
        webSocketServer.sendToAllClient(jsonString);

    }

    /**
     * 查询历史订单
     *
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult findHistoryOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        val orderVOS = new ArrayList<OrderVO>();
        //分页查询
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        //先查找订单
        Page<Orders> orders = orderMapper.findHistoryOrders(ordersPageQueryDTO);
        //再根据订单id查找订单明细
        for (Orders order : orders.getResult()){
            val orderVO = new OrderVO();
            List<OrderDetail> details = orderDetailMapper.findOrdersDetails(order.getId());
            BeanUtils.copyProperties(order, orderVO);
            orderVO.setOrderDetailList(details);
            orderVOS.add(orderVO);
        }
        return new PageResult(orders.getTotal(), orderVOS);
    }

    /**
     * 查询当前订单
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult getOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        //分页查询
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());
        Page<Orders> orders = orderMapper.getOrders(ordersPageQueryDTO);
        return new PageResult(orders.getTotal(), orders.getResult());
    }

    /**
     * 查询订单状态
     */
    @Override
    public OrderStatisticsVO getStaticStatistics() {
        OrderStatisticsVO statistic = orderMapper.getStatistic();
        if (statistic == null) {
            statistic= new OrderStatisticsVO();
            statistic.setToBeConfirmed(0);
            statistic.setConfirmed(0);
            statistic.setDeliveryInProgress(0);
        }
        return statistic;
    }

    /**
     * 获取订单详情
     * @return
     */
    @Override
    public OrderVO getOrderDetails(Long id) {
        //先从orderdetail表中查询订单明细
        List<OrderDetail> orderDetails = orderDetailMapper.findOrdersDetails(id);
        // 再从orders表中查询订单信息
        Orders orders = orderMapper.getById(id);
        // 封装到OrderVO中
        val orderVO = new OrderVO();
        BeanUtils.copyProperties(orders, orderVO);
        orderVO.setOrderDetailList(orderDetails);
        return orderVO;
    }

    /**
     * 接单
     * @param ordersConfirmDTO
     */
    @Override
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        val build = Orders.builder().id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .build();
        orderMapper.update(build);
    }

    /**
     * 取消接单
     * @param ordersCancelDTO
     */
    @Override
    public void cancel(OrdersCancelDTO ordersCancelDTO) {
        val build = Orders.builder().id(ordersCancelDTO.getId())
                .cancelReason(ordersCancelDTO.getCancelReason())
                .status(Orders.CANCELLED)
                .build();
        orderMapper.update(build);
    }

    /**
     * 拒绝接单
     * @param ordersRejectionDTO
     */
    @Override
    public void reject(OrdersRejectionDTO ordersRejectionDTO) {
        val build = Orders.builder()
                .id(ordersRejectionDTO.getId())
                .status(Orders.CANCELLED)
                .rejectionReason(ordersRejectionDTO.getRejectionReason())
                .build();
        orderMapper.update(build);
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    public void delivery(Long id) {
        val build = Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .build();
        orderMapper.update(build);
    }

    /**
     * 订单完成
     * @param id
     */
    @Override
    public void complete(Long id) {
        val build = Orders.builder()
                .id(id).
                status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now())
                .build();
        orderMapper.update(build);
    }

    /**
     * 用户取消订单
     * @param id
     */
    @Override
    public void cancelByUser(Long id) {
        val orders = orderMapper.getById(id);// 获取订单id
        if (orders == null) { // 订单不存在
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 如果在派送或者商家已接单则需要打电话协商接单
        if (orders.getStatus()>2){
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        val build = Orders.builder().build();
        // 商家未接单可直接取消订单
        if (orders.getStatus() == Orders.TO_BE_CONFIRMED){
            //调用微信接口退款pass
            build.setPayStatus(Orders.REFUND);
        }
        build.setId(id);
        build.setStatus(Orders.CANCELLED);
        build.setCancelReason("用户取消订单");
        orderMapper.update(build);
    }

    /**
     * 用户再来一单
     * @param id
     */
    @Override
    public void repetition(Long id) {
        // 根据订单id查询订单与订单详情
        val byId = orderMapper.getById(id);
        val ordersDetails = orderDetailMapper.findOrdersDetails(id);
        if (byId == null || ordersDetails == null) { // 如果订单不存在
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        // 插入订单
        ordersDetails.forEach(orderDetail -> {
            val shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail, shoppingCart);
            shoppingCart.setUserId(BaseContext.getCurrentId());
            shoppingCart.setCreateTime(LocalDateTime.now());
            shoppingCartMapper.insert(shoppingCart);
        });
    }

    /**
     * 订单提醒
     * @param id
     */
    @Override
    public void reminder(Long id) {
        val byId = orderMapper.getById(id);
        if (byId ==null){
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        val map = new HashMap<>();
        map.put("type", 2);
        map.put("orderId", id);
        map.put("content","订单号"+byId.getNumber());
        webSocketServer.sendToAllClient(JSON.toJSONString(map));
    }
}
