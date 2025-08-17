package com.example.doodle.repo;

import com.example.doodle.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

/** Simple CRUD repository for users. */
public interface UserRepository extends JpaRepository<User, UUID> {}
