package com.project.home_system.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class DockerClientConfig {

    @Bean("dockerRestClient")
    public RestClient dockerRestClient(
            DockerProperties properties
    ) {

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(30));

        return RestClient.builder()
                .baseUrl(properties.getHostUrl())
                .requestFactory(factory)
                .build();
    }
}