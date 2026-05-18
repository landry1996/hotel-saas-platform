package com.toltect.hotelplatform.technical.web;

public record RequestContext(
        String requestId,
        String clientIp,
        String userAgent
) {
}
