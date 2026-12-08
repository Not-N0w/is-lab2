package com.github.not.n0w.islab2.service.impl;

import com.github.not.n0w.islab2.exception.ConflictException;
import com.github.not.n0w.islab2.model.user.Role;
import com.github.not.n0w.islab2.model.user.UserEntity;
import com.github.not.n0w.islab2.repository.UserRepository;
import com.github.not.n0w.islab2.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserEntity addUser(String username, String password) {
        if(getUserByUsername(username) != null) {
            log.error("User with username {} already exists", username);
            throw new BadCredentialsException("User already exists");
        }

        UserEntity user = new UserEntity(
                username,
                passwordEncoder.encode(password),
                Set.of(Role.ROLE_USER)
                );
        return userRepository.save(user);
    }

    @Override
    public UserEntity getUserByUsername(String username) {
        return userRepository.getUserByUsername(username);
    }

    @Override
    @Transactional
    public UserEntity findOrCreateYandexUser(String yandexId, String login) {
        UserEntity user = userRepository.findByYandexId(yandexId).orElse(null);
        if (user == null) {
            String password = passwordEncoder.encode(UUID.randomUUID().toString());
            int inserted = userRepository.insertYandexUser(login, password, yandexId);
            user = userRepository.findByYandexId(yandexId)
                    .orElseThrow(() -> new ConflictException("Yandex login is already taken"));
            if (inserted == 1) user.setRoles(new HashSet<>(Set.of(Role.ROLE_USER)));
        }

        if (login.equals(user.getUsername())) return user;
        if (userRepository.getUserByUsername(login) != null) {
            throw new ConflictException("Yandex login is already taken");
        }
        user.setUsername(login);
        return user;
    }
}
