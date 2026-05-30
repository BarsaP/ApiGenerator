package com.hutech.drivers;

import com.hutech.drivers.security.JwtUtil;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SpringBootApplication
@RestController
public class DriversApplication {

    private final JwtUtil jwtUtil;

    public DriversApplication(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public static void main(String[] args) {
        SpringApplication.run(DriversApplication.class, args);
    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    @PostMapping("/login")
    public String login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        // In a real app, validate password here against a UserDetailsService
        return jwtUtil.generateToken(username);
    }
}
