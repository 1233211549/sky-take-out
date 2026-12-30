package com.sky.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.xml.crypto.Data;
import java.util.Date;

@Component

public class Mytask {

//    @Scheduled(cron = "0/5 * * * * *")
    public void run() {
        System.out.println("任务执行了..."+new Date());
    }
}
