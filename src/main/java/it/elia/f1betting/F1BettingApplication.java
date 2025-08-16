package it.elia.f1betting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableRetry
@EnableAsync
public class F1BettingApplication {

    public static void main(String[] args) {
        SpringApplication.run(F1BettingApplication.class, args);
    }

}
