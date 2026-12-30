package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.service.TurnoverReportService;
import com.sky.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

@Api(tags = "统计营业额数据接口")
@RestController
@RequestMapping("/admin/report")
public class ReportController {
    @Autowired
    private TurnoverReportService turnoverReportService;

    /**
     * 统计营业额
     *
     * @param begin
     * @param end
     * @return
     */
    @ApiOperation("统计营业额数据")
    @GetMapping("/turnoverStatistics")
    public Result<TurnoverReportVO> getStatistic(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(turnoverReportService.getStatistic(begin, end));
    }
    /**
     * 统计用户数量
     *
     * @param begin
     * @param end
     * @return
     */
    @ApiOperation("统计用户数量数据")
    @GetMapping("/userStatistics")
    public Result<UserReportVO> getUserStatistic(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(turnoverReportService.getUserStatistic(begin, end));
    }
    /**
     * 统计订单数量
     *
     * @param begin
     * @param end
     * @return
     */
    @ApiOperation("统计订单数量数据")
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> getOrderStatistic(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(turnoverReportService.getOrderStatistic(begin, end));
    }
    /**
     * 统计top10销量排行
     *
     * @param begin
     * @param end
     * @return
     */
    @ApiOperation("统计top10销量排行")
    @GetMapping("/top10")
    public Result<SalesTop10ReportVO> getTop10(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {
        return Result.success(turnoverReportService.getTop10(begin, end));
    }

    /**
     * 导出营业额数据
     * @param response
     */
    @ApiOperation("导出营业额数据")
    @GetMapping("/export")
    public void export(HttpServletResponse response) {
        turnoverReportService.export(response);
    }
}
