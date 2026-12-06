package com.nexaforge.agentwall.policy;

import com.nexaforge.agentwall.policy.service.PolicyEvaluationService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class PolicyServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PolicyServiceApplication.class, args);
    }

    @Bean
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    /** Seeds OPA with the bundled default policy once the app (and its DB) is up. */
    @Bean
    ApplicationRunner seedPolicyRunner(PolicyEvaluationService policyEvaluationService) {
        return args -> policyEvaluationService.seedDefaultPolicyIfAbsent();
    }
}
