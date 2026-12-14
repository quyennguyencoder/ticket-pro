package com.nguyenquyen.ticketpro.ddd.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeycloakJwtRoleConverterTest {

    private final KeycloakJwtRoleConverter converter = new KeycloakJwtRoleConverter();

    @Test
    void convert_mapsRealmAccessRolesWithRolePrefix() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .claim("realm_access", Map.of("roles", List.of("USER", "ROLE_ADMIN")))
                .build();

        Collection<GrantedAuthority> authorities = converter.convert(jwt);
        List<String> names = authorities.stream().map(GrantedAuthority::getAuthority).toList();

        assertEquals(2, names.size());
        assertTrue(names.contains("ROLE_USER"));
        assertTrue(names.contains("ROLE_ADMIN"));
    }

    @Test
    void convert_returnsEmptyWhenRealmAccessMissing() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("sub-123")
                .build();

        assertTrue(converter.convert(jwt).isEmpty());
    }
}
