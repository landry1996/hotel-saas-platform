package com.toltect.hotelplatform.technical.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class JwtTokenService {

    private final JwtProperties properties;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtTokenService(JwtProperties properties) {
        this.properties = properties;
        this.algorithm = Algorithm.HMAC256(properties.getSecret());
        this.verifier = JWT.require(algorithm)
                .withIssuer(properties.getIssuer())
                .build();
    }

    public String generateToken(String subject, String email, String tenantCode, List<String> roles) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuer(properties.getIssuer())
                .withSubject(subject)
                .withClaim("email", email)
                .withClaim("tenant_code", tenantCode)
                .withClaim("roles", roles)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(properties.getExpirationSeconds())))
                .sign(algorithm);
    }

    public JwtPrincipal parse(String token) {
        DecodedJWT decodedJWT = verifier.verify(token);
        return new JwtPrincipal(
                decodedJWT.getSubject(),
                decodedJWT.getClaim("email").asString(),
                decodedJWT.getClaim("tenant_code").asString(),
                decodedJWT.getClaim("roles").asList(String.class)
        );
    }

    public String extractTenantCode(String token) {
        if (!StringUtils.hasText(token)) {
            return null;
        }
        return parse(token).tenantCode();
    }
}
