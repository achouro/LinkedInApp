package com.LinkedInApp.connections_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic sendConnectionRequest() {
        return new NewTopic("send_connection_request_topic", 3, (short) 1);
    }

    @Bean
    public NewTopic acceptConnectionRequest() {
        return new NewTopic("accept_connection_request_topic", 3, (short) 1);
    }


}
