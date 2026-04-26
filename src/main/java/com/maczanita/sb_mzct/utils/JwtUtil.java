package com.maczanita.sb_mzct.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.maczanita.sb_mzct.jwt.JwtProperties;
import org.springframework.stereotype.Component;

import java.sql.Date;
import java.time.Instant;
import java.util.List;

@Component
public class JwtUtil {

    private final Algorithm algorithm;
    private final JwtProperties props;

    public JwtUtil(JwtProperties props) {
        this.props = props;
        this.algorithm = Algorithm.HMAC256(props.getSecret());
    }

    public String generateAccessToken(String username,
                                      String rol,
                                      Long sucursalId,
                                      List<String> permisos) {

        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(props.getAccessTokenExpiration());

        return JWT.create()
                .withIssuer("maczanita-system")
                .withSubject(username)
                .withClaim("rol", rol)
                .withClaim("sucursalId", sucursalId)
                .withClaim("permisos", permisos)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiration))
                .sign(algorithm);
    }

    public String generateRefreshToken(String username) {

        Instant now = Instant.now();
        Instant expiration = now.plusSeconds(props.getRefreshTokenExpiration());

        return JWT.create()
                .withIssuer("maczanita-system")
                .withSubject(username)
                .withClaim("type", "refresh")
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(expiration))
                .sign(algorithm);
    }

    public DecodedJWT validateToken(String token) {
        return JWT.require(algorithm)
                .withIssuer("maczanita-system")
                .build()
                .verify(token);
    }

    public String getUsernameFromToken(String token) {
        return validateToken(token).getSubject();
    }

    public long getRefreshExpiration() {
        return props.getRefreshTokenExpiration();
    }

}

