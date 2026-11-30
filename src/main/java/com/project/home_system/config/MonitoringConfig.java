package com.project.home_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.scheduling.annotation.EnableScheduling;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.HttpURLConnection;

@Configuration
@EnableScheduling
public class MonitoringConfig {

    @Bean("monitoringRestClient")
    public RestClient monitoringRestClient(
        MonitoringProperties properties
    ) {

        SimpleClientHttpRequestFactory factory =
            new SimpleClientHttpRequestFactory() {

                @Override
                protected void prepareConnection(
                    HttpURLConnection connection,
                    String httpMethod
                ) throws IOException {

                    super.prepareConnection(
                        connection,
                        httpMethod
                    );

                    connection.setInstanceFollowRedirects(false);
                }
            };

        factory.setConnectTimeout(
            properties.getConnectTimeoutMs()
        );

        factory.setReadTimeout(
            properties.getReadTimeoutMs()
        );

        return RestClient.builder()
            .requestFactory(factory)
            .build();
    }
}