package com.example.abcxyz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class AbcxyzApplication {

    @GetMapping("/check")
    public String testapi() {
        return "we're good";
    }

    public static void main(String[] args) {
        SpringApplication.run(AbcxyzApplication.class, args);
    }

}
