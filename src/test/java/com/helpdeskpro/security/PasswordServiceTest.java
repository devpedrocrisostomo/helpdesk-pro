package com.helpdeskpro.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordServiceTest {
    private final PasswordService passwordService = new PasswordService();

    @Test
    void hashNaoGuardaSenhaEmTextoPuro() {
        assertNotEquals("senha-forte", passwordService.hash("senha-forte"));
    }

    @Test
    void verificaSenhaCorretaERejeitaIncorreta() {
        String hash = passwordService.hash("senha-forte");

        assertTrue(passwordService.verify("senha-forte", hash));
        assertFalse(passwordService.verify("senha-errada", hash));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentes() {
        assertNotEquals(passwordService.hash("senha-forte"), passwordService.hash("senha-forte"));
    }
}
