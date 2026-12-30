package dev.finora_ai.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = {"dev.finora_ai.authservice.repository"})
public class App {

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
