package com.toltect.hotelplatform.identity.domain.port.out;

public interface HashPasswordPort {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
