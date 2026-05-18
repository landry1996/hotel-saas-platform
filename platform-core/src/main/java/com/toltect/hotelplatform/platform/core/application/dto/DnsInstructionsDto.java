package com.toltect.hotelplatform.platform.core.application.dto;

public record DnsInstructionsDto(
        String cnameHost,
        String cnameTarget,
        String txtHost,
        String txtValue
) {
}
