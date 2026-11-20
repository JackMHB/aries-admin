package com.aries.admin;

import com.aries.admin.common.annotation.AriesStarter;
import org.springframework.boot.SpringApplication;

/**
 * 启动类
 *
 * @author aries
 * @version 1.0
 * @date 2026-06-05
 */
@AriesStarter
public class AriesApplication {


    public static void main(String[] args) {
        SpringApplication.run(AriesApplication.class, args);
    }
}
