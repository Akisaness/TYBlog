package com.typroject.tyblogserver;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan(basePackages = {"com.typroject.tyblogserver", "com.typroject.tyblogcore"})
@MapperScan("com.typroject.tyblogserver.mapper")
@EnableScheduling  // 启用定时任务
public class TyblogServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TyblogServerApplication.class, args);
	}

}
