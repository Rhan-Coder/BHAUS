package com.cituccs.bhaus.repository;

import com.cituccs.bhaus.entity.Role;
import com.cituccs.bhaus.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByRoleOrderByFullName(Role role);
    long countByRoomIdAndRole(Long roomId, Role role);
}
