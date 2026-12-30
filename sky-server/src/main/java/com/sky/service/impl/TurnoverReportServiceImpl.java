package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.TurnoverReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import lombok.val;
import lombok.var;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TurnoverReportServiceImpl implements TurnoverReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceServiceImpl workspaceService;

    /**
     * 统计营业额
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getStatistic(LocalDate begin, LocalDate end) {
        //先构造datelist日期
        ArrayList<LocalDate> localDates = new ArrayList<>();
        localDates.add(begin);
        while (!begin.equals(end)) { //先获取日期列表
            begin = begin.plusDays(1);
            localDates.add(begin);
        }
        //获取营业额数据
        ArrayList<Double> turnoverList = new ArrayList<>();//构造营业额列表
        val map = new HashMap<>();//构造传参
        for (LocalDate localDate : localDates) {
            val beginTime = LocalDateTime.of(localDate, LocalTime.MIN);//当天起始时间
            val endTime = LocalDateTime.of(localDate, LocalTime.MAX);//当天结束时间
            map.put("begin", beginTime);
            map.put("end", endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.getTurnover(map);
            turnover = turnover == null ? 0.0 : turnover; //如果为空则设为0.0
            turnoverList.add(turnover);
        }

        return TurnoverReportVO
                .builder()
                .dateList(StringUtils.join(localDates, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }

    /**
     * 统计用户数量
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistic(LocalDate begin, LocalDate end) {
        ArrayList<LocalDate> dates = new ArrayList<>(); //构造日期
        dates.add(begin);
        while (!begin.equals(end)) { //先获取日期列表
            begin = begin.plusDays(1);
            dates.add(begin);
        }
        var totalUsers = new ArrayList<Integer>(); // 用来存储总用户数量
        val newUsers = new ArrayList<Integer>(); //用来存储新增用户数量
        for (LocalDate date : dates) {
            val map = new HashMap<>(); //参数构造
            map.put("end", LocalDateTime.of(date, LocalTime.MAX));
            Integer count = userMapper.getUserCounts(map); //用户总人数
            map.put("begin", LocalDateTime.of(date, LocalTime.MIN));
            Integer newUserCount = userMapper.getUserCounts(map);//新增用户人数
            totalUsers.add(count);
            newUsers.add(newUserCount);
        }
        return UserReportVO.builder()
                .dateList(StringUtils.join(dates, ","))
                .totalUserList(StringUtils.join(totalUsers, ","))
                .newUserList(StringUtils.join(newUsers, ","))
                .build();
    }

    /**
     * 统计订单数量
     *
     * @param begin
     * @param end
     * @return
     */

    @Override
    public OrderReportVO getOrderStatistic(LocalDate begin, LocalDate end) {
        val dates = new ArrayList<LocalDate>(); //构造日期
        dates.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dates.add(begin);
        }
        val dailycounts = new ArrayList<Integer>(); //用来存储每日订单数
        val dailyValidCounts = new ArrayList<Integer>(); //用来存储每日有效订单数
        for (LocalDate date : dates) {
            val map = new HashMap<>();
            map.put("begin", LocalDateTime.of(date, LocalTime.MIN));
            map.put("end", LocalDateTime.of(date, LocalTime.MAX));
            dailycounts.add(orderMapper.getOrderCount(map));
            map.put("status", Orders.COMPLETED);
            dailyValidCounts.add(orderMapper.getOrderCount(map));
        }
        Integer sum = dailycounts.stream().reduce(0, Integer::sum); //总订单数
        Integer validSum = dailyValidCounts.stream().reduce(0, Integer::sum); //总的有效订单数
        double orderCompletionRate = 0;
        if (sum != 0) {
            orderCompletionRate = (double) validSum / sum;
        }
        // 构造返回值
        return OrderReportVO.builder()
                .dateList(StringUtils.join(dates, ","))
                .orderCountList(StringUtils.join(dailycounts, ","))
                .validOrderCountList(StringUtils.join(dailyValidCounts, ","))
                .totalOrderCount(sum)
                .validOrderCount(validSum)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 统计Top10商品销售
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        LocalDateTime begin_time = LocalDateTime.of(begin, LocalTime.MIN);//开始时间
        LocalDateTime end_time = LocalDateTime.of(end, LocalTime.MAX);//结束时间
        List<GoodsSalesDTO> goodsSalesDTO = orderMapper.getTop10(begin_time, end_time);
        List<String> names = goodsSalesDTO.stream()// 构造商品名称列表
                .map(GoodsSalesDTO::getName)
                .collect(Collectors.toList());
        String nameList = StringUtils.join(names, ","); // 商品名称列表
        List<Integer> numbers = goodsSalesDTO.stream()// 构造商品数量列表
                .map(GoodsSalesDTO::getNumber)
                .collect(Collectors.toList());
        String numberList = StringUtils.join(numbers, ","); // 商品数量列表

        return SalesTop10ReportVO.builder()// 构造返回值
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }

    /**
     * 导出营业额数据
     *
     * @param response
     */
    @Override
    public void export(HttpServletResponse response) {
        //获取当前时间
        val now = LocalDate.now();
        val lastDay = now.minusDays(1); //昨天
        val lastMonth = now.minusDays(30);//30天前
        //查询业务数据
        val businessDataVO = workspaceService.getBusinessData(LocalDateTime.of(lastMonth, LocalTime.MIN), LocalDateTime.of(lastDay, LocalTime.MAX));
        // 将业务数据写入Excel表格中
        val resourceAsStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");//反射获取Excel
        try {
            val sheets = new XSSFWorkbook(resourceAsStream);// 创建工作簿
            val sheet = sheets.getSheetAt(0);// 获取第一个工作表
            sheet.getRow(1).getCell(1).setCellValue(lastMonth + "~" + lastDay);
            val row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
            val row1 = sheet.getRow(4);//换行
            row1.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row1.getCell(4).setCellValue(businessDataVO.getUnitPrice());
            // 具体明细写入
            for (int i = 0; i < 30; i++) {
                var time = lastMonth.plusDays(i);
                val businessDataVO1 = workspaceService.getBusinessData(LocalDateTime.of(time, LocalTime.MIN), LocalDateTime.of(time, LocalTime.MAX));//查询当天营业数据
                val rowi = sheet.getRow(7 + i); // 获取第i行
                rowi.getCell(1).setCellValue(time.toString());
                rowi.getCell(2).setCellValue(businessDataVO1.getTurnover());
                rowi.getCell(3).setCellValue(businessDataVO1.getValidOrderCount());
                rowi.getCell(4).setCellValue(businessDataVO1.getOrderCompletionRate());
                rowi.getCell(5).setCellValue(businessDataVO1.getUnitPrice());
                rowi.getCell(6).setCellValue(businessDataVO1.getNewUsers());
            }
            //返回给客户端下载
            val outputStream = response.getOutputStream();
            sheets.write(outputStream);
            //关闭资源
            outputStream.close();
            sheets.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}
