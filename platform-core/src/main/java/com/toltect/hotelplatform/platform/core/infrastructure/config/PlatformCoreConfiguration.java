package com.toltect.hotelplatform.platform.core.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PlatformDomainProperties.class)
public class PlatformCoreConfiguration {
}
