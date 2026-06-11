package com.example.internshippoc;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;


@SpringBootApplication
public class InternshippocApplication {
	@PostConstruct
	public void init() {
		// Forces the entire Spring Boot application context to execute under IST
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
	}


		public static void main(String[] args) {
		SpringApplication.run(InternshippocApplication.class, args);
	}

}
