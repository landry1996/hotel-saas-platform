package com.toltect.hotelplatform.notification.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(NotificationDispatchProperties.class)
public class NotificationInfrastructureConfiguration {
}
