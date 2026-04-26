package com.maczanita.sb_mzct.service.impl;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.maczanita.sb_mzct.dto.request.AuthRequest;
import com.maczanita.sb_mzct.dto.request.RefreshRequest;
import com.maczanita.sb_mzct.dto.response.AuthResponse;
import com.maczanita.sb_mzct.entity.PermisoEntity;
import com.maczanita.sb_mzct.entity.RefreshTokenEntity;
import com.maczanita.sb_mzct.entity.UserEntity;
import com.maczanita.sb_mzct.utils.JwtUtil;
import com.maczanita.sb_mzct.repository.RefreshTokenRepository;
import com.maczanita.sb_mzct.repository.UserRepository;
import com.maczanita.sb_mzct.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public AuthResponse login(AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        UserEntity user = userRepository.findByUsernameWithRolAndPermisos(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String rol = user.getRol().getNombre();
        Long sucursalId = user.getSucursal().getId();

        List<String> permisos = user.getRol().getPermisos()
                .stream()
                .map(PermisoEntity::getCodigo)
                .toList();

        String accessToken = jwtUtil.generateAccessToken(
                user.getUsername(),
                rol,
                sucursalId,
                permisos
        );

        String refreshToken = jwtUtil.generateRefreshToken(
                user.getUsername()
        );

        saveOrUpdateRefreshToken(user, refreshToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshRequest request) {

        String token = request.getRefreshToken();
        DecodedJWT decoded;
        try {
            decoded = jwtUtil.validateToken(token);
        } catch (Exception e) {
            throw new RuntimeException("Refresh token inválido");
        }
        if (!"refresh".equals(decoded.getClaim("type").asString())) {
            throw new RuntimeException("El token no es un refresh token");
        }

        RefreshTokenEntity saved = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Refresh token no registrado"));

        if (saved.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Refresh token expirado");
        }

        UserEntity user = saved.getUser();

        List<String> permisos = user.getRol().getPermisos()
                .stream()
                .map(PermisoEntity::getCodigo)
                .toList();

        String newAccessToken = jwtUtil.generateAccessToken(
                user.getUsername(),
                user.getRol().getNombre(),
                user.getSucursal().getId(),
                permisos
        );

        return new AuthResponse(newAccessToken, token);
    }

    private void saveOrUpdateRefreshToken(UserEntity user, String token) {
        RefreshTokenEntity entity = refreshTokenRepository.findByUser(user)
                .orElse(new RefreshTokenEntity());
        entity.setUser(user);
        entity.setToken(token);
        entity.setExpiresAt(Instant.now().plusSeconds(jwtUtil.getRefreshExpiration()));
        refreshTokenRepository.save(entity);
    }
}