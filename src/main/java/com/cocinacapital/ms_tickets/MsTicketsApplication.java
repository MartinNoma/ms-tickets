package com.cocinacapital.ms_tickets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MsTicketsApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsTicketsApplication.class, args);
	}

}
