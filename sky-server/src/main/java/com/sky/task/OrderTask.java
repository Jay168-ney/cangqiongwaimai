package com.sky.task;

import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;
    /**
     处理超时订单的方法*
     */
    //每分钟触发一次
    @Scheduled(cron = "0 * * * * ?" )
    public void processTimeoutOrder(){
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);

        List<Orders> list = orderMapper.getByStatusAndOrderTimeLt(Orders.PENDING_PAYMENT, time);
        if(list!=null&&list.size()>0){
         for(Orders orders:list){
orders.setStatus(Orders.CANCELLED);
orders.setCancelReason("订单超时，自动取消");
orders.setCancelTime(LocalDateTime.now());
orderMapper.update(orders);
         }

        }
    }

    /*
     * 每天凌晨一点定时取消
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void cancelOrders(){
        log.info("定时处理处于派送中的订单");
        LocalDateTime time= LocalDateTime.now().plusHours(-1);
        List<Orders> byStatusAndOrderTimeLt = orderMapper.getByStatusAndOrderTimeLt(Orders.DELIVERY_IN_PROGRESS, time);
        if(byStatusAndOrderTimeLt!=null&&byStatusAndOrderTimeLt.size()>0){
           for (Orders orders:byStatusAndOrderTimeLt) {
               orders.setStatus(Orders.COMPLETED);
           orders.setCancelReason("订单超时，自动取消");
           orders.setCancelTime(LocalDateTime.now());
           orderMapper.update(orders);
       }
       }

    }



}
