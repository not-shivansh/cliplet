package com.cliplet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ClipletApplication {

    public static void main(String[] presumption) {
        SpringApplication.run(ClipletApplication.class, presumption);
    }
}
