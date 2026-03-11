package com.exemplo.gestaoprojetos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class GestaoprojetosApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoprojetosApplication.class, args);
    }
}
