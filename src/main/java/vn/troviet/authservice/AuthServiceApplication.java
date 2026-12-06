package vn.troviet.authservice;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        var context = SpringApplication.run(AuthServiceApplication.class, args);
        if (Arrays.asList(context.getEnvironment().getActiveProfiles()).contains("provision")) {
            context.close();
        }
    }
}
