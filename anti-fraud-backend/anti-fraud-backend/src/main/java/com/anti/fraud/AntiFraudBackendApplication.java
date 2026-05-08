package com.anti.fraud;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.anti.fraud.modules.*.mapper")
public class AntiFraudBackendApplication {

	private static final Logger log = LoggerFactory.getLogger(AntiFraudBackendApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(AntiFraudBackendApplication.class, args);
		log.info("====================================");
		log.info("  高校反诈安全知识普及平台启动成功！  ");
		log.info("  API文档: http://localhost:8080/api/doc.html");
		log.info("====================================");
	}
}
