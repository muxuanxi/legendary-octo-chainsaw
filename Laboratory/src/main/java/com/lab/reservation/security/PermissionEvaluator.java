package com.lab.reservation.security;

import com.lab.reservation.entity.Laboratory;
import com.lab.reservation.entity.User;
import com.lab.reservation.repository.LaboratoryRepository;
import com.lab.reservation.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * 权限评估器
 * 自定义权限验证逻辑，支持方法级权限控制
 * 
 * @author System
 */
@Component
public class PermissionEvaluator implements org.springframework.security.access.PermissionEvaluator {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LaboratoryRepository laboratoryRepository;

    /**
     * 权限评估
     * 
     * @param authentication 认证信息
     * @param targetDomainObject 目标对象（如实验室ID、用户ID等）
     * @param permission 权限（如"manage"、"approve"等）
     * @return 是否有权限
     */
    @Override
    public boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || targetDomainObject == null || permission == null) {
            return false;
        }

        String username = authentication.getName();
        String perm = permission.toString();

        try {
            User user = userRepository.findByUsernameAndDeletedFalse(username)
                .orElse(null);
            
            if (user == null) {
                return false;
            }

            String roleCode = user.getRole() != null ? user.getRole().getRoleCode() : null;

            // 管理员拥有所有权限
            if ("ADMIN".equals(roleCode)) {
                return true;
            }

            // 根据权限类型进行判断
            switch (perm) {
                case "manage_laboratory":
                    // 管理实验室：管理员或实验室负责人
                    if ("ADMIN".equals(roleCode)) {
                        return true;
                    }
                    if (targetDomainObject instanceof Long) {
                        Long labId = (Long) targetDomainObject;
                        Laboratory laboratory = laboratoryRepository.findById(labId)
                            .filter(l -> !l.getDeleted())
                            .orElse(null);
                        if (laboratory != null && laboratory.getAdmin() != null) {
                            return laboratory.getAdmin().getId().equals(user.getId());
                        }
                    }
                    return false;

                case "approve_reservation":
                    // 审核预约：教师或管理员
                    return "TEACHER".equals(roleCode) || "ADMIN".equals(roleCode);

                case "manage_user":
                    // 用户管理：仅管理员
                    return "ADMIN".equals(roleCode);

                case "manage_equipment":
                    // 设备管理：仅管理员
                    return "ADMIN".equals(roleCode);

                case "view_statistics":
                    // 查看统计：所有角色
                    return true;

                case "export_report":
                    // 导出报表：仅管理员
                    return "ADMIN".equals(roleCode);

                default:
                    return false;
            }
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 权限评估（通过ID）
     * 
     * @param authentication 认证信息
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param permission 权限
     * @return 是否有权限
     */
    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (targetId instanceof Long) {
            return hasPermission(authentication, targetId, permission);
        }
        return false;
    }
}

