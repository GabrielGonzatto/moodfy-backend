package com.moodfy.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
public class MoodfyBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoodfyBackendApplication.class, args);
	}

}
