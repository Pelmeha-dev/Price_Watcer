package com.PriceWatcher.pricewatcher;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class PriceWatcherApplication {

	public static void main(String[] args) {
		SpringApplication.run(PriceWatcherApplication.class, args);
	}

}
