package com.nexaforge.agentwall.attest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AttestServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AttestServiceApplication.class, args);
    }
}
