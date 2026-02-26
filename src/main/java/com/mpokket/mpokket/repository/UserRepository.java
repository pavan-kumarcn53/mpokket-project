package com.mpokket.mpokket.repository;

import com.mpokket.mpokket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
}