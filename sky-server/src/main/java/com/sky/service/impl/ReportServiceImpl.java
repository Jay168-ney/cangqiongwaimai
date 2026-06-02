package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;
    @Override
     public TurnoverReportVO getTurnoverStatistics(LocalDate begin,LocalDate end){
        //获取日期
        List<LocalDate>list=new ArrayList<>();
        list.add(begin);
        while(!begin.isEqual(end)) {
            begin =begin.plusDays(1);
            list.add(begin);
        }
        String join = StringUtils.join(list, ",");

        //营业额
        //select sum(count) from dde where localtime>begin&&localtime<end and status=5;
        List<Double>turnoverList=new ArrayList<>();
        for(LocalDate data:list){
            LocalDateTime beginTime=LocalDateTime.of(data, LocalTime.MIN);
            LocalDateTime endTime=LocalDateTime.of(data,LocalTime.MAX);
            Map map=new HashMap();
            map.put("begin",beginTime);
            map.put("end",endTime);
            map.put("status", Orders.COMPLETED);
            Double   dd    = orderMapper.sumByMap(map);
            dd=dd==null?0.0:dd;
            turnoverList.add(dd);
        }


        return TurnoverReportVO.
                builder().
                dateList(join).
                turnoverList(StringUtils.join(turnoverList,",")).
                build();
    }
    /*
    统计用户数据
    */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> datelist = new ArrayList<>();
        datelist.add(begin);
        while (!begin.isEqual(end)) {
            begin = begin.plusDays(1);
            datelist.add(begin);
        }
        //存放每天的新增用户
        List<Integer> newUserList = new ArrayList<>();
        //存放每天总用户
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : datelist) {
             LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
             LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
             Map map = new HashMap();
             map.put("end", endTime);
             //总用户数量
             Integer totalUser = userMapper.countByMap(map);

             map.put("begin", beginTime);
             //新增用户数量
             Integer newUser = userMapper.countByMap(map);
        totalUserList.add(totalUser);
        newUserList.add(newUser);
        }
        return UserReportVO.builder()
                .dateList(StringUtils.join(datelist, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .build();
    }
    /*
    统计订单数据
     */
    @Override
    public OrderReportVO getOrdersStatistics(LocalDate begin, LocalDate end) {

        List<LocalDate> datelist = new ArrayList<>();
        datelist.add(begin);
        while (!begin.isEqual(end)) {
            begin = begin.plusDays(1);
            datelist.add(begin);
        }
        //存放每天订单数量
        List<Integer> orderCountList = new ArrayList<>();
        //存放每天有效订单数量
        List<Integer> validOrderCountList = new ArrayList<>();
        for (LocalDate date : datelist) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
             LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
             //查询每天的订单数量
             Integer orderCount = getOrderCount(beginTime, endTime, null);
             //存放每天的有效订单数量
              Integer validOrderCount = getOrderCount(beginTime, endTime, Orders.COMPLETED);

              orderCountList.add(orderCount);
              validOrderCountList.add(validOrderCount);
        }
        //计算区间内的订单总数量
        Integer totalOrderCount = orderCountList.stream().reduce(Integer::sum).get();
        //计算区间内的有效订单总数量
        Integer validOrderCount = validOrderCountList.stream().reduce(Integer::sum).get();
         //订单完成率
        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }
        return OrderReportVO.builder()
                .dateList(StringUtils.join(datelist, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
        }

        private Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status) {
            Map map = new HashMap();
            map.put("begin", begin);
            map.put("end", end);
            map.put("status", status);
            return orderMapper.countByMap(map);
        }
        @Override
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        List<GoodsSalesDTO> salesDTOS=orderMapper.getTop10(beginTime, endTime);
        List<String> names = salesDTOS.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        String nameList = StringUtils.join(names, ",");

    List<String> numbers = salesDTOS.stream().map(GoodsSalesDTO::getNumber).map(String::valueOf).collect(Collectors.toList());
        String numberList = StringUtils.join(numbers, ",");
        return SalesTop10ReportVO.builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }
    @Override
    public void exportBusinessData(HttpServletResponse response) {
    //1. 查询数据库，获取营业数据--获取近30天的数据
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);
        // 查询概览数据
        BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(begin,LocalTime.MIN),LocalDateTime.of(end,LocalTime.MAX));
        //2.通过Poi将数据写入excel中
        InputStream in = this.getClass().getResourceAsStream("/template/运营数据报表模板.xlsx");

        try {
            XSSFWorkbook workbook = new XSSFWorkbook(in);
            XSSFSheet sheet = workbook.getSheet("Sheet1");
            sheet.getRow(1).getCell(1).setCellValue(begin + "至" + end);
            //获得第四行
            XSSFRow row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessData.getTurnover());
            row.getCell(4).setCellValue(businessData.getValidOrderCount());
            row.getCell(6).setCellValue(businessData.getOrderCompletionRate());
            //获得第五行
            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessData.getNewUsers());
            row.getCell(4).setCellValue(businessData.getUnitPrice());


            //填充明确的数据
            for(int i = 0; i < 30; i++){
                LocalDate date = begin.plusDays(i);
                BusinessDataVO data = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                row = sheet.getRow(7 + i);
                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(data.getTurnover());
                row.getCell(3).setCellValue(data.getValidOrderCount());
                row.getCell(4).setCellValue(data.getOrderCompletionRate());
                row.getCell(5).setCellValue(data.getNewUsers());
                row.getCell(6).setCellValue(data.getUnitPrice());
            }
            //通过输出流将excel文件下载到浏览器
            ServletOutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            workbook.close();
            outputStream.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}