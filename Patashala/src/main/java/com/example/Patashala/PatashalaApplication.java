package com.example.Patashala;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.File;

@SpringBootApplication
public class PatashalaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PatashalaApplication.class, args);
	}

	@Bean
	public CommandLineRunner startupInfo() {
		return args -> {
			System.out.println("Patashala application started.");
			// Ensure uploads dir exists (path from application.properties)
			String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
			File up = new File(uploadDir);
			if (!up.exists()) {
				boolean ok = up.mkdirs();
				System.out.println("Created uploads dir: " + uploadDir + " -> " + ok);
			} else {
				System.out.println("Uploads dir exists: " + uploadDir);
			}
		};
	}

}
