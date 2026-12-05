package com.github.not.n0w.islab2.repository;

import com.github.not.n0w.islab2.model.user.UserEntity;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<UserEntity, Integer> {
    UserEntity getUserById(Integer id);
    UserEntity getUserByUsername(String username);
}
