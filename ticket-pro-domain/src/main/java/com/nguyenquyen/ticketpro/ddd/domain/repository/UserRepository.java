package com.nguyenquyen.ticketpro.ddd.domain.repository;

import com.nguyenquyen.ticketpro.ddd.domain.model.entity.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByEmail(String email);
    Optional<User> findByKeycloakId(String keycloakId);
    User save(User user);
    Optional<User> findById(Long id);
}
