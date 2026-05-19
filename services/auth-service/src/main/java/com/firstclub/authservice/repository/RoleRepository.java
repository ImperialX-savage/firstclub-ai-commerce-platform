package com.firstclub.authservice.repository;

import com.firstclub.authservice.entity.Role;
import com.firstclub.authservice.entity.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
