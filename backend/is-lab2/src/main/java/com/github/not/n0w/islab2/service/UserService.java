package com.github.not.n0w.islab2.service;

import com.github.not.n0w.islab2.model.user.UserEntity;

public interface UserService {
    UserEntity addUser(String username, String password);
    UserEntity getUserByUsername(String username);
    UserEntity findOrCreateYandexUser(String yandexId, String login);
}
