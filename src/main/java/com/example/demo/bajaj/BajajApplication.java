package com.example.demo.bajaj;

import com.example.demo.bajaj.Service.TestFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@RequiredArgsConstructor
public class BajajApplication implements CommandLineRunner {

    private final TestFlowService testFlowService;

    public static void main(String[] args) {
        SpringApplication.run(BajajApplication.class, args);
    }

    @Override
    public void run(String... args) {
        // No REST controller, everything kicks off here
        testFlowService.runFlow();
    }
}
