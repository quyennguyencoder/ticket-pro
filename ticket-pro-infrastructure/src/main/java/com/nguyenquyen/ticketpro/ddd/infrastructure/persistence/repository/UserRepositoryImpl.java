package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;

import com.nguyenquyen.ticketpro.ddd.domain.model.entity.User;
import com.nguyenquyen.ticketpro.ddd.domain.repository.UserRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.UserJPAMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJPAMapper userJPAMapper;

    @Override
    public Optional<User> findByEmail(String email) {
        return userJPAMapper.findByEmail(email);
    }

    @Override
    public Optional<User> findByKeycloakId(String keycloakId) {
        return userJPAMapper.findByKeycloakId(keycloakId);
    }

    @Override
    public User save(User user) {
        return userJPAMapper.save(user);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userJPAMapper.findById(id);
    }
}
