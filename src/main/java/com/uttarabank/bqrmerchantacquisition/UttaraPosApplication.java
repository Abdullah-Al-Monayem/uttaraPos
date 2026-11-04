package com.uttarabank.bqrmerchantacquisition;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class UttaraPosApplication {

	public static void main(String[] args) {
		SpringApplication.run(UttaraPosApplication.class, args);
	}

}

