package com.lab.reservation.repository;

import com.lab.reservation.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 角色Repository
 * 
 * @author System
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    /**
     * 根据角色编码查找角色
     */
    Optional<Role> findByRoleCodeAndDeletedFalse(String roleCode);

    /**
     * 根据角色编码查找角色（包括已删除）
     */
    Optional<Role> findByRoleCode(String roleCode);
}

