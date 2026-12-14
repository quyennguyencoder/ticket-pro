package com.nguyenquyen.ticketpro.ddd.infrastructure.security;

import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.ticketpro.ddd.domain.model.entity.User;
import com.nguyenquyen.ticketpro.ddd.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.Map;

/**
 * Resolves the local numeric {@code userId} from the authenticated Keycloak {@link Jwt}
 * using Redis cache and just-in-time user provisioning.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CurrentUserService {

    private static final String CACHE_PREFIX = "auth:kc:";
    private static final Duration CACHE_TTL = Duration.ofHours(6);

    private final UserRepository userRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public Long requireCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String keycloakSub = jwt.getSubject();
        if (keycloakSub == null || keycloakSub.isBlank()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Long cachedId = getFromCache(keycloakSub);
        if (cachedId != null) {
            return cachedId;
        }

        User user = userRepository.findByKeycloakId(keycloakSub)
                .orElseGet(() -> linkOrProvisionUser(keycloakSub, jwt));

        putInCache(keycloakSub, user.getId());
        return user.getId();
    }

    private User linkOrProvisionUser(String keycloakSub, Jwt jwt) {
        String email = resolveEmail(keycloakSub, jwt);
        return userRepository.findByEmail(email)
                .map(existing -> {
                    existing.setKeycloakId(keycloakSub);
                    return userRepository.save(existing);
                })
                .orElseGet(() -> createUser(keycloakSub, email, jwt));
    }

    private User createUser(String keycloakSub, String email, Jwt jwt) {
        User newUser = new User()
                .setKeycloakId(keycloakSub)
                .setEmail(email)
                .setRole(resolvePrimaryRole(jwt));
        try {
            return userRepository.save(newUser);
        } catch (DataIntegrityViolationException ex) {
            // Handle concurrent first-request race condition
            return userRepository.findByKeycloakId(keycloakSub)
                    .or(() -> userRepository.findByEmail(email))
                    .orElseThrow(() -> ex);
        }
    }

    private String resolveEmail(String keycloakSub, Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email != null && !email.isBlank()) {
            return email;
        }
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        if (preferredUsername != null && !preferredUsername.isBlank()) {
            return preferredUsername;
        }
        return keycloakSub + "@keycloak.local";
    }

    private String resolvePrimaryRole(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof Collection<?> roles && roles.contains("ADMIN")) {
            return "ROLE_ADMIN";
        }
        return "ROLE_USER";
    }

    private Long getFromCache(String keycloakSub) {
        try {
            String value = stringRedisTemplate.opsForValue().get(CACHE_PREFIX + keycloakSub);
            return value != null ? Long.parseLong(value) : null;
        } catch (Exception ex) {
            log.warn("Failed to read Keycloak userId cache for sub={}: {}", keycloakSub, ex.getMessage());
            return null;
        }
    }

    private void putInCache(String keycloakSub, Long userId) {
        try {
            stringRedisTemplate.opsForValue().set(CACHE_PREFIX + keycloakSub, String.valueOf(userId), CACHE_TTL);
        } catch (Exception ex) {
            log.warn("Failed to write Keycloak userId cache for sub={}: {}", keycloakSub, ex.getMessage());
        }
    }
}
