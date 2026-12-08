package com.github.not.n0w.islab2.repository;

import com.github.not.n0w.islab2.model.user.UserEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.userdetails.User;

import java.util.Optional;

public interface UserRepository extends CrudRepository<UserEntity, Integer> {
    UserEntity getUserById(Integer id);
    UserEntity getUserByUsername(String username);
    Optional<UserEntity> findByYandexId(String yandexId);

    @Modifying
    @Query(value = """
            INSERT INTO users (username, password, yandex_id)
            VALUES (:username, :passwordHash, :yandexId)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertYandexUser(@Param("username") String username, @Param("passwordHash") String passwordHash,
                         @Param("yandexId") String yandexId);
}
