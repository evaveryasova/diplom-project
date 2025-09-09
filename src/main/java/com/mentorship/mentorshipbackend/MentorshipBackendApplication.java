package com.mentorship.mentorshipbackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@EnableMethodSecurity
@SpringBootApplication
public class MentorshipBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MentorshipBackendApplication.class, args);
    }

}
