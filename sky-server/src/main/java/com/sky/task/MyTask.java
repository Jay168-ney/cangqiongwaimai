
package com.sky.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@Slf4j
public class MyTask {
    //@Scheduled(cron = "*/10 * * * * ?")
    public void runTask1() {
        log.info("task1 is running...",new Date());
    }
}
