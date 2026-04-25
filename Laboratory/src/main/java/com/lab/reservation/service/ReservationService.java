package com.lab.reservation.service;

import com.lab.reservation.dto.*;
import com.lab.reservation.entity.Laboratory;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.entity.User;
import com.lab.reservation.exception.BusinessException;
import com.lab.reservation.repository.LaboratoryRepository;
import com.lab.reservation.repository.ReservationRepository;
import com.lab.reservation.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约服务类
 * 
 * @author System
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              LaboratoryRepository laboratoryRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.laboratoryRepository = laboratoryRepository;
        this.userRepository = userRepository;
    }

    /**
     * 创建预约
     */
    @Transactional
    public ReservationDetailDTO createReservation(ReservationCreateDTO dto, String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Long labId = dto.getLabId();
        if (labId == null) {
            throw new BusinessException("INVALID_LAB_ID", "实验室ID不能为空");
        }
        Laboratory laboratory = laboratoryRepository.findById(labId)
            .filter(l -> !l.getDeleted())
            .orElseThrow(() -> new BusinessException("LAB_NOT_FOUND", "实验室不存在"));

        // 检查实验室状态
        if (laboratory.getStatus() == 0) {
            throw new BusinessException("LAB_CLOSED", "实验室已关闭，无法预约");
        }

        // 检查时间有效性
        if (dto.getStartTime().isAfter(dto.getEndTime())) {
            throw new BusinessException("INVALID_TIME", "开始时间不能晚于结束时间");
        }

        if (dto.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("INVALID_TIME", "开始时间不能早于当前时间");
        }

        // 检查时间冲突
        if (reservationRepository.hasConflict(dto.getLabId(), dto.getStartTime(), dto.getEndTime(), null)) {
            throw new BusinessException("TIME_CONFLICT", "该时间段已被预约");
        }

        // 检查是否在开放时间内
        if (laboratory.getOpenTime() != null && laboratory.getCloseTime() != null) {
            LocalDateTime startDateTime = dto.getStartTime();
            LocalDateTime endDateTime = dto.getEndTime();
            
            int startHour = startDateTime.getHour();
            int startMinute = startDateTime.getMinute();
            int endHour = endDateTime.getHour();
            int endMinute = endDateTime.getMinute();
            
            int openHour = laboratory.getOpenTime().getHour();
            int openMinute = laboratory.getOpenTime().getMinute();
            int closeHour = laboratory.getCloseTime().getHour();
            int closeMinute = laboratory.getCloseTime().getMinute();
            
            if (startHour < openHour || (startHour == openHour && startMinute < openMinute) ||
                endHour > closeHour || (endHour == closeHour && endMinute > closeMinute)) {
                throw new BusinessException("OUT_OF_HOURS", "预约时间不在实验室开放时间内");
            }
        }

        // 创建预约
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setLaboratory(laboratory);
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        reservation.setPurpose(dto.getPurpose());
        reservation.setStatus(0); // 待审核
        reservation.setDeleted(false);

        reservation = reservationRepository.save(reservation);
        return convertToDetailDTO(reservation);
    }

    /**
     * 查询我的预约
     */
    public List<ReservationDetailDTO> getMyReservations(String username, 
                                                        Integer status, 
                                                        LocalDate startDate, 
                                                        LocalDate endDate) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Specification<Reservation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 当前用户的预约
            predicates.add(cb.equal(root.get("user").get("id"), user.getId()));
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 状态筛选
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            // 开始日期筛选
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startTime"), startDate.atStartOfDay()));
            }
            
            // 结束日期筛选
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endTime"), endDate.atTime(23, 59, 59)));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        List<Reservation> reservations = reservationRepository.findAll(spec);
        return reservations.stream()
            .map(this::convertToDetailDTO)
            .collect(Collectors.toList());
    }

    /**
     * 获取预约详情
     */
    public ReservationDetailDTO getReservationById(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "预约ID不能为空");
        }
        Reservation reservation = reservationRepository.findById(id)
            .filter(r -> !r.getDeleted())
            .orElseThrow(() -> new BusinessException("RESERVATION_NOT_FOUND", "预约不存在"));
        
        return convertToDetailDTO(reservation);
    }

    /**
     * 修改预约
     */
    @Transactional
    public ReservationDetailDTO updateReservation(Long id, ReservationUpdateDTO dto, String username) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "预约ID不能为空");
        }
        Reservation reservation = reservationRepository.findById(id)
            .filter(r -> !r.getDeleted())
            .orElseThrow(() -> new BusinessException("RESERVATION_NOT_FOUND", "预约不存在"));

        // 检查是否为当前用户的预约
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        if (!reservation.getUser().getId().equals(user.getId())) {
            throw new BusinessException("PERMISSION_DENIED", "无权修改此预约");
        }

        // 只能修改未开始的预约
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("RESERVATION_STARTED", "预约已开始，无法修改");
        }

        // 检查时间有效性
        LocalDateTime newStartTime = dto.getStartTime() != null ? dto.getStartTime() : reservation.getStartTime();
        LocalDateTime newEndTime = dto.getEndTime() != null ? dto.getEndTime() : reservation.getEndTime();

        if (newStartTime.isAfter(newEndTime)) {
            throw new BusinessException("INVALID_TIME", "开始时间不能晚于结束时间");
        }

        // 检查时间冲突（排除当前预约）
        if (reservationRepository.hasConflict(
            reservation.getLaboratory().getId(), 
            newStartTime, 
            newEndTime, 
            id)) {
            throw new BusinessException("TIME_CONFLICT", "该时间段已被预约");
        }

        // 更新预约信息
        if (dto.getStartTime() != null) {
            reservation.setStartTime(dto.getStartTime());
        }
        if (dto.getEndTime() != null) {
            reservation.setEndTime(dto.getEndTime());
        }
        if (dto.getPurpose() != null) {
            reservation.setPurpose(dto.getPurpose());
        }
        
        // 修改后需要重新审核
        reservation.setStatus(0);
        reservation.setApprover(null);
        reservation.setApproveTime(null);
        reservation.setApproveRemark(null);

        reservation = reservationRepository.save(reservation);
        return convertToDetailDTO(reservation);
    }

    /**
     * 取消预约
     */
    @Transactional
    public void cancelReservation(Long id, String username) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "预约ID不能为空");
        }
        Reservation reservation = reservationRepository.findById(id)
            .filter(r -> !r.getDeleted())
            .orElseThrow(() -> new BusinessException("RESERVATION_NOT_FOUND", "预约不存在"));

        // 检查是否为当前用户的预约
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        if (!reservation.getUser().getId().equals(user.getId())) {
            throw new BusinessException("PERMISSION_DENIED", "无权取消此预约");
        }

        // 只能取消未开始的预约
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("RESERVATION_STARTED", "预约已开始，无法取消");
        }

        reservation.setStatus(3); // 已取消
        reservationRepository.save(reservation);
    }

    /**
     * 获取待审核预约列表（分页）
     */
    public Page<ReservationDetailDTO> getPendingReservations(Pageable pageable, String username) {
        if (pageable == null) {
            throw new BusinessException("INVALID_PAGEABLE", "分页参数不能为空");
        }
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Specification<Reservation> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 待审核状态
            predicates.add(cb.equal(root.get("status"), 0));
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 如果是教师，只能看到自己管理的实验室的预约
            if ("TEACHER".equals(user.getRole().getRoleCode())) {
                // 这里需要根据实际情况判断，暂时允许查看所有待审核预约
                // 实际应该检查实验室的管理员是否为当前用户
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<Reservation> reservationPage = reservationRepository.findAll(spec, pageable);
        return reservationPage.map(this::convertToDetailDTO);
    }

    /**
     * 审核预约
     */
    @Transactional
    public ReservationDetailDTO approveReservation(Long id, ApproveDTO dto, String username) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "预约ID不能为空");
        }
        Reservation reservation = reservationRepository.findById(id)
            .filter(r -> !r.getDeleted())
            .orElseThrow(() -> new BusinessException("RESERVATION_NOT_FOUND", "预约不存在"));

        // 检查预约状态
        if (reservation.getStatus() != 0) {
            throw new BusinessException("RESERVATION_ALREADY_PROCESSED", "预约已处理，无法重复审核");
        }

        User approver = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        // 权限检查：教师只能审核自己管理的实验室的预约，管理员可以审核所有
        if ("TEACHER".equals(approver.getRole().getRoleCode())) {
            // 检查是否为该实验室的管理员
            Laboratory lab = reservation.getLaboratory();
            if (lab.getAdmin() == null || !lab.getAdmin().getId().equals(approver.getId())) {
                throw new BusinessException("PERMISSION_DENIED", "无权审核此预约");
            }
        } else if (!"ADMIN".equals(approver.getRole().getRoleCode())) {
            throw new BusinessException("PERMISSION_DENIED", "无权审核预约");
        }

        // 如果审批通过，检查时间冲突
        if (dto.getStatus() == 1) {
            if (reservationRepository.hasConflict(
                reservation.getLaboratory().getId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                id)) {
                throw new BusinessException("TIME_CONFLICT", "该时间段已被预约，无法通过");
            }
        }

        // 更新预约状态
        reservation.setStatus(dto.getStatus());
        reservation.setApprover(approver);
        reservation.setApproveTime(LocalDateTime.now());
        reservation.setApproveRemark(dto.getRemark());

        reservation = reservationRepository.save(reservation);
        return convertToDetailDTO(reservation);
    }

    /**
     * 检查时间冲突
     */
    public boolean checkConflict(Long labId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        if (startTime.isAfter(endTime)) {
            throw new BusinessException("INVALID_TIME", "开始时间不能晚于结束时间");
        }

        return reservationRepository.hasConflict(labId, startTime, endTime, excludeId);
    }

    /**
     * 获取实验室预约日历数据
     */
    public List<ReservationCalendarDTO> getReservationCalendar(Long labId, String month) {
        // 解析月份（格式：YYYY-MM）
        String[] parts = month.split("-");
        int year = Integer.parseInt(parts[0]);
        int monthValue = Integer.parseInt(parts[1]);

        List<Reservation> reservations = reservationRepository.findByLaboratoryIdAndMonth(labId, year, monthValue);

        return reservations.stream()
            .map(r -> {
                ReservationCalendarDTO dto = new ReservationCalendarDTO();
                dto.setId(r.getId());
                dto.setStartTime(r.getStartTime());
                dto.setEndTime(r.getEndTime());
                dto.setStatus(r.getStatus());
                dto.setUserName(r.getUser().getRealName() != null ? 
                    r.getUser().getRealName() : r.getUser().getUsername());
                dto.setLabName(r.getLaboratory().getLabName());
                dto.setPurpose(r.getPurpose());
                
                // 生成标题
                String title = dto.getUserName();
                if (r.getPurpose() != null && !r.getPurpose().isEmpty()) {
                    title += " - " + r.getPurpose();
                }
                dto.setTitle(title);
                
                return dto;
            })
            .collect(Collectors.toList());
    }

    /**
     * 转换为ReservationDetailDTO
     */
    private ReservationDetailDTO convertToDetailDTO(Reservation reservation) {
        ReservationDetailDTO dto = new ReservationDetailDTO();
        dto.setId(reservation.getId());
        dto.setUserId(reservation.getUser().getId());
        dto.setUserName(reservation.getUser().getRealName() != null ? 
            reservation.getUser().getRealName() : reservation.getUser().getUsername());
        dto.setLabId(reservation.getLaboratory().getId());
        dto.setLabName(reservation.getLaboratory().getLabName());
        dto.setLabNumber(reservation.getLaboratory().getLabNumber());
        dto.setStartTime(reservation.getStartTime());
        dto.setEndTime(reservation.getEndTime());
        dto.setPurpose(reservation.getPurpose());
        dto.setStatus(reservation.getStatus());
        dto.setCreateTime(reservation.getCreateTime());

        if (reservation.getApprover() != null) {
            dto.setApproverId(reservation.getApprover().getId());
            dto.setApproverName(reservation.getApprover().getRealName() != null ? 
                reservation.getApprover().getRealName() : reservation.getApprover().getUsername());
        }
        if (reservation.getApproveTime() != null) {
            dto.setApproveTime(reservation.getApproveTime());
        }
        dto.setApproveRemark(reservation.getApproveRemark());

        return dto;
    }
}

