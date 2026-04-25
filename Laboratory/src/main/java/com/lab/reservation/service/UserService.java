package com.lab.reservation.service;

import com.lab.reservation.dto.*;
import com.lab.reservation.entity.User;
import com.lab.reservation.exception.BusinessException;
import com.lab.reservation.repository.RoleRepository;
import com.lab.reservation.repository.UserRepository;
import com.lab.reservation.security.JwtTokenProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户服务类
 * 
 * @author System
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public UserService(UserRepository userRepository, 
                      RoleRepository roleRepository,
                      PasswordEncoder passwordEncoder,
                      JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * 用户注册
     */
    @Transactional
    public UserProfileDTO register(UserRegisterDTO dto) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsernameAndDeletedFalse(dto.getUsername())) {
            throw new BusinessException("USERNAME_EXISTS", "用户名已存在");
        }

        // 检查学号/工号是否已存在
        if (dto.getUserNumber() != null && userRepository.existsByUserNumberAndDeletedFalse(dto.getUserNumber())) {
            throw new BusinessException("USER_NUMBER_EXISTS", "学号/工号已存在");
        }

        // 检查邮箱是否已存在
        if (dto.getEmail() != null && userRepository.existsByEmailAndDeletedFalse(dto.getEmail())) {
            throw new BusinessException("EMAIL_EXISTS", "邮箱已存在");
        }

        // 检查手机号是否已存在
        if (dto.getPhone() != null && userRepository.existsByPhoneAndDeletedFalse(dto.getPhone())) {
            throw new BusinessException("PHONE_EXISTS", "手机号已存在");
        }

        // 查找角色
        var role = roleRepository.findByRoleCodeAndDeletedFalse(dto.getRoleCode())
            .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "角色不存在"));

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setUserNumber(dto.getUserNumber());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(role);
        user.setStatus(1);
        user.setDeleted(false);

        user = userRepository.save(user);
        return convertToProfileDTO(user);
    }

    /**
     * 用户登录
     */
    public LoginResponseDTO login(LoginDTO dto) {
        User user = userRepository.findByUsernameAndDeletedFalse(dto.getUsername())
            .orElseThrow(() -> new BusinessException("LOGIN_FAILED", "用户名或密码错误"));

        // 验证密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("LOGIN_FAILED", "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("USER_DISABLED", "用户已被禁用");
        }

        // 生成JWT Token
        String token = jwtTokenProvider.generateToken(user.getUsername());

        // 返回用户信息和Token
        UserProfileDTO userInfo = convertToProfileDTO(user);
        return new LoginResponseDTO(token, userInfo);
    }

    /**
     * 获取当前用户信息
     */
    public UserProfileDTO getCurrentUserProfile(String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        return convertToProfileDTO(user);
    }

    /**
     * 更新个人信息
     */
    @Transactional
    public UserProfileDTO updateProfile(String username, UserUpdateDTO dto) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        // 验证原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("PASSWORD_ERROR", "原密码错误");
        }

        // 检查邮箱是否被其他用户使用
        if (dto.getEmail() != null && !dto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmailAndDeletedFalse(dto.getEmail())) {
                throw new BusinessException("EMAIL_EXISTS", "邮箱已被使用");
            }
            user.setEmail(dto.getEmail());
        }

        // 检查手机号是否被其他用户使用
        if (dto.getPhone() != null && !dto.getPhone().equals(user.getPhone())) {
            if (userRepository.existsByPhoneAndDeletedFalse(dto.getPhone())) {
                throw new BusinessException("PHONE_EXISTS", "手机号已被使用");
            }
            user.setPhone(dto.getPhone());
        }

        user = userRepository.save(user);
        return convertToProfileDTO(user);
    }

    /**
     * 修改密码
     */
    @Transactional
    public void updatePassword(String username, PasswordUpdateDTO dto) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        // 验证原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("PASSWORD_ERROR", "原密码错误");
        }

        // 更新密码
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * 根据ID查询用户（管理员权限）
     */
    public UserProfileDTO getUserById(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "用户ID不能为空");
        }
        User user = userRepository.findById(id)
            .filter(u -> !u.getDeleted())
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        return convertToProfileDTO(user);
    }

    /**
     * 分页查询用户列表（管理员权限）
     */
    public Page<UserProfileDTO> getUserList(Pageable pageable, String username, String roleCode, Integer status) {
        if (pageable == null) {
            throw new BusinessException("INVALID_PAGEABLE", "分页参数不能为空");
        }
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 用户名模糊查询
            if (username != null && !username.trim().isEmpty()) {
                predicates.add(cb.like(root.get("username"), "%" + username + "%"));
            }
            
            // 角色查询
            if (roleCode != null && !roleCode.trim().isEmpty()) {
                predicates.add(cb.equal(root.get("role").get("roleCode"), roleCode));
            }
            
            // 状态查询
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<User> userPage = userRepository.findAll(spec, pageable);
        return userPage.map(this::convertToProfileDTO);
    }

    /**
     * 修改用户状态（管理员权限）
     */
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "用户ID不能为空");
        }
        User user = userRepository.findById(id)
            .filter(u -> !u.getDeleted())
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        user.setStatus(status);
        userRepository.save(user);
    }

    /**
     * 删除用户（软删除，管理员权限）
     */
    @Transactional
    public void deleteUser(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "用户ID不能为空");
        }
        User user = userRepository.findById(id)
            .filter(u -> !u.getDeleted())
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        user.setDeleted(true);
        userRepository.save(user);
    }

    /**
     * 转换为UserProfileDTO
     */
    private UserProfileDTO convertToProfileDTO(User user) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setUserNumber(user.getUserNumber());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setStatus(user.getStatus());
        
        if (user.getRole() != null) {
            dto.setRoleName(user.getRole().getRoleName());
            dto.setRoleCode(user.getRole().getRoleCode());
        }
        
        return dto;
    }
}

