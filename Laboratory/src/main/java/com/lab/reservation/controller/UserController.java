package com.lab.reservation.controller;

import com.lab.reservation.dto.*;
import com.lab.reservation.service.UserService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/users")
public class UserController extends BaseController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseResult<UserProfileDTO> register(@Valid @RequestBody UserRegisterDTO dto) {
        UserProfileDTO userInfo = userService.register(dto);
        return success("注册成功", userInfo);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseResult<LoginResponseDTO> login(@Valid @RequestBody LoginDTO dto) {
        LoginResponseDTO response = userService.login(dto);
        return success("登录成功", response);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public ResponseResult<UserProfileDTO> getProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfileDTO userInfo = userService.getCurrentUserProfile(username);
        return success(userInfo);
    }

    /**
     * 修改个人信息
     */
    @PutMapping("/profile")
    public ResponseResult<UserProfileDTO> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UserUpdateDTO dto) {
        String username = authentication.getName();
        UserProfileDTO userInfo = userService.updateProfile(username, dto);
        return success("修改成功", userInfo);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public ResponseResult<String> updatePassword(
            Authentication authentication,
            @Valid @RequestBody PasswordUpdateDTO dto) {
        String username = authentication.getName();
        userService.updatePassword(username, dto);
        return success("密码修改成功");
    }

    /**
     * 根据ID查询用户（管理员权限）
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<UserProfileDTO> getUserById(@PathVariable Long id) {
        UserProfileDTO userInfo = userService.getUserById(id);
        return success(userInfo);
    }

    /**
     * 分页查询用户列表（管理员权限）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Page<UserProfileDTO>> getUserList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<UserProfileDTO> userPage = userService.getUserList(pageable, username, role, status);
        return success(userPage);
    }

    /**
     * 修改用户状态（管理员权限）
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<String> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Integer status) {
        userService.updateUserStatus(id, status);
        return success("状态修改成功");
    }

    /**
     * 删除用户（软删除，管理员权限）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return success("删除成功");
    }
}

