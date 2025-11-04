package com.user.annotation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching   // ✅ Enables Spring’s caching support
public class UmsRadisWithAnnotaionApplication {

	public static void main(String[] args) {
		SpringApplication.run(UmsRadisWithAnnotaionApplication.class, args);
	}

}
