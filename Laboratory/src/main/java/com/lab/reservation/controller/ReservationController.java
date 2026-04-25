package com.lab.reservation.controller;

import com.lab.reservation.dto.*;
import com.lab.reservation.service.ReservationService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController extends BaseController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * 创建预约
     */
    @PostMapping
    public ResponseResult<ReservationDetailDTO> createReservation(
            Authentication authentication,
            @Valid @RequestBody ReservationCreateDTO dto) {
        String username = authentication.getName();
        ReservationDetailDTO reservation = reservationService.createReservation(dto, username);
        return success("预约创建成功，等待审核", reservation);
    }

    /**
     * 查询我的预约
     */
    @GetMapping
    public ResponseResult<List<ReservationDetailDTO>> getMyReservations(
            Authentication authentication,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        String username = authentication.getName();
        List<ReservationDetailDTO> reservations = reservationService.getMyReservations(
            username, status, startDate, endDate);
        return success(reservations);
    }

    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public ResponseResult<ReservationDetailDTO> getReservationById(@PathVariable Long id) {
        ReservationDetailDTO reservation = reservationService.getReservationById(id);
        return success(reservation);
    }

    /**
     * 修改预约
     */
    @PutMapping("/{id}")
    public ResponseResult<ReservationDetailDTO> updateReservation(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ReservationUpdateDTO dto) {
        String username = authentication.getName();
        ReservationDetailDTO reservation = reservationService.updateReservation(id, dto, username);
        return success("修改成功，需要重新审核", reservation);
    }

    /**
     * 取消预约
     */
    @DeleteMapping("/{id}")
    public ResponseResult<String> cancelReservation(
            Authentication authentication,
            @PathVariable Long id) {
        String username = authentication.getName();
        reservationService.cancelReservation(id, username);
        return success("取消成功");
    }

    /**
     * 获取待审核预约列表（教师/管理员）
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseResult<Page<ReservationDetailDTO>> getPendingReservations(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        String username = authentication.getName();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<ReservationDetailDTO> reservationPage = reservationService.getPendingReservations(pageable, username);
        return success(reservationPage);
    }

    /**
     * 审核预约
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseResult<ReservationDetailDTO> approveReservation(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ApproveDTO dto) {
        String username = authentication.getName();
        ReservationDetailDTO reservation = reservationService.approveReservation(id, dto, username);
        return success("审核成功", reservation);
    }

    /**
     * 检查时间冲突
     */
    @GetMapping("/conflict")
    public ResponseResult<Boolean> checkConflict(
            @RequestParam Long labId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) Long excludeId) {
        
        boolean hasConflict = reservationService.checkConflict(labId, startTime, endTime, excludeId);
        return success(hasConflict);
    }

    /**
     * 获取实验室预约日历数据
     */
    @GetMapping("/calendar")
    public ResponseResult<List<ReservationCalendarDTO>> getReservationCalendar(
            @RequestParam Long labId,
            @RequestParam String month) {
        
        List<ReservationCalendarDTO> calendarData = reservationService.getReservationCalendar(labId, month);
        return success(calendarData);
    }
}

