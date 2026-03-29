package com.wisely.library.repository;

import com.wisely.library.entity.Role;
import com.wisely.library.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByName(UserRole name);

    boolean existsByName(UserRole name);
}
