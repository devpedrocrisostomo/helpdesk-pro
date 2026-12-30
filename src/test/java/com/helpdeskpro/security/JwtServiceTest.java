package com.helpdeskpro.security;

import com.helpdeskpro.config.AppConfig;
import com.helpdeskpro.exception.ApiException;
import com.helpdeskpro.model.entity.User;
import com.helpdeskpro.model.enums.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private static final String SECRET = "segredo-de-teste-com-mais-de-32-bytes-0001";
    private static final String OTHER_SECRET = "outro-segredo-de-teste-com-mais-de-32-bytes";

    @Test
    void tokenValidoPreservaDadosDoUsuario() {
        JwtService service = serviceWith(SECRET, 60);

        JwtClaims claims = service.validate(service.createToken(user()).value());

        assertEquals(7L, claims.userId());
        assertEquals("tecnico@helpdeskpro.local", claims.email());
        assertEquals(UserRole.TECHNICIAN, claims.role());
    }

    @Test
    void rejeitaTokenAssinadoComOutroSegredo() {
        String token = serviceWith(OTHER_SECRET, 60).createToken(user()).value();

        assertThrows(ApiException.class, () -> serviceWith(SECRET, 60).validate(token));
    }

    @Test
    void rejeitaTokenExpirado() {
        JwtService service = serviceWith(SECRET, -5);
        String token = service.createToken(user()).value();

        assertThrows(ApiException.class, () -> service.validate(token));
    }

    @Test
    void exigeSegredoComPeloMenos32Bytes() {
        JwtService service = serviceWith("curto", 60);

        assertThrows(IllegalStateException.class, () -> service.createToken(user()));
    }

    private static JwtService serviceWith(String secret, long expirationMinutes) {
        JwtService service = new JwtService();
        service.appConfig = new AppConfig() {
            @Override
            public String jwtSecret() {
                return secret;
            }

            @Override
            public long jwtExpirationMinutes() {
                return expirationMinutes;
            }
        };
        return service;
    }

    private static User user() {
        User user = new User();
        user.setId(7L);
        user.setEmail("tecnico@helpdeskpro.local");
        user.setRole(UserRole.TECHNICIAN);
        return user;
    }
}
