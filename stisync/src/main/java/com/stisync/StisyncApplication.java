package com.stisync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StisyncApplication {
	public static void main(String[] args) {
		SpringApplication.run(StisyncApplication.class, args);
		System.out.println("========================================");
		System.out.println("STISync Application is running!");
		System.out.println("Server: http://localhost:8080");
		System.out.println("========================================");
	}
}