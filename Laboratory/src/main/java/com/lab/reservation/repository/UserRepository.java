package com.lab.reservation.repository;

import com.lab.reservation.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户Repository
 * 
 * @author System
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    /**
     * 根据用户名查找用户（未删除）
     */
    Optional<User> findByUsernameAndDeletedFalse(String username);

    /**
     * 根据用户名查找用户（包括已删除）
     */
    Optional<User> findByUsername(String username);

    /**
     * 根据学号/工号查找用户（未删除）
     */
    Optional<User> findByUserNumberAndDeletedFalse(String userNumber);

    /**
     * 根据邮箱查找用户（未删除）
     */
    Optional<User> findByEmailAndDeletedFalse(String email);

    /**
     * 根据手机号查找用户（未删除）
     */
    Optional<User> findByPhoneAndDeletedFalse(String phone);

    /**
     * 检查用户名是否存在（未删除）
     */
    boolean existsByUsernameAndDeletedFalse(String username);

    /**
     * 检查学号/工号是否存在（未删除）
     */
    boolean existsByUserNumberAndDeletedFalse(String userNumber);

    /**
     * 检查邮箱是否存在（未删除）
     */
    boolean existsByEmailAndDeletedFalse(String email);

    /**
     * 检查手机号是否存在（未删除）
     */
    boolean existsByPhoneAndDeletedFalse(String phone);

    /**
     * 分页查询用户（未删除）
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false")
    Page<User> findAllNotDeleted(Pageable pageable);
}

