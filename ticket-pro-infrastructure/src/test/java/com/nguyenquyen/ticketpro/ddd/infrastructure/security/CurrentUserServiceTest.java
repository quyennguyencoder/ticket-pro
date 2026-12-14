package com.nguyenquyen.ticketpro.ddd.infrastructure.security;

import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.ticketpro.ddd.domain.model.entity.User;
import com.nguyenquyen.ticketpro.ddd.domain.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrentUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private CurrentUserService currentUserService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void mockJwt(String sub, String email, List<String> roles) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(sub)
                .claim("email", email)
                .claim("realm_access", Map.of("roles", roles))
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @Test
    void requireCurrentUserId_throwsUnauthorizedWhenNoAuth() {
        AppException ex = assertThrows(AppException.class, () -> currentUserService.requireCurrentUserId());
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), ex.getCode());
    }

    @Test
    void requireCurrentUserId_returnsCachedIdWhenPresent() {
        mockJwt("kc-sub-1", "user@vetautet.com", List.of("USER"));
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("auth:kc:kc-sub-1")).thenReturn("42");

        Long userId = currentUserService.requireCurrentUserId();

        assertEquals(42L, userId);
        verifyNoInteractions(userRepository);
    }

    @Test
    void requireCurrentUserId_provisionsNewUserOnCacheMiss() {
        mockJwt("kc-sub-2", "new@vetautet.com", List.of("USER"));
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("auth:kc:kc-sub-2")).thenReturn(null);
        when(userRepository.findByKeycloakId("kc-sub-2")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("new@vetautet.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(99L);
            return u;
        });

        Long userId = currentUserService.requireCurrentUserId();

        assertEquals(99L, userId);
        verify(valueOperations).set(eq("auth:kc:kc-sub-2"), eq("99"), any(Duration.class));
    }
}
