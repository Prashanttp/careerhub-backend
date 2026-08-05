package com.careerhub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@org.springframework.cache.annotation.EnableCaching
public class CareerhubApplication {

	public static void main(String[] args) {
		SpringApplication.run(CareerhubApplication.class, args);
	}

}
