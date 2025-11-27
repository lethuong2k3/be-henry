package com.victor_dev.henry;

import com.victor_dev.henry.model.Role;
import com.victor_dev.henry.model.User;
import com.victor_dev.henry.repository.UserRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class HenryApplication {

	public static void main(String[] args) {
		SpringApplication.run(HenryApplication.class, args);
	}

//	@Bean
//	CommandLineRunner commandLineRunner(UserRepo userRepository, PasswordEncoder passwordEncoder) {
//		return args -> {
//			User user = new User();
//			user.setEmail("admin@gmail.com");
//			user.setName("admin");
//			user.setPassword(passwordEncoder.encode("admin"));
//			user.setRole(Role.ADMIN);
//			userRepository.save(user);
//		};
//	}
}
