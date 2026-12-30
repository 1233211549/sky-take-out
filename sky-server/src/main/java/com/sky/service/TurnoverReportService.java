package com.sky.service;

import com.sky.vo.*;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

public interface TurnoverReportService {
    /**
     * 统计营业额
     *
     * @param begin
     * @param end
     * @return
     */
    TurnoverReportVO getStatistic(LocalDate begin, LocalDate end);

    /**
     * 统计用户数量
     *
     * @param begin
     * @param end
     * @return
     */
    UserReportVO getUserStatistic(LocalDate begin, LocalDate end);

    /**
     * 统计订单数量
     *
     * @param begin
     * @param end
     * @return
     */
    OrderReportVO getOrderStatistic(LocalDate begin, LocalDate end);

    /**
     * 统计top10销量排行
     * @param begin
     * @param end
     * @return
     */
    SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end);

    /**
     * 导出营业额数据
     * @param response
     */
    void export(HttpServletResponse response);
}
