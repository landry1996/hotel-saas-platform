package com.toltect.hotelplatform.technical.observability;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ObservabilityProperties.class, OpenTelemetryProperties.class})
public class ObservabilityConfiguration {
}
