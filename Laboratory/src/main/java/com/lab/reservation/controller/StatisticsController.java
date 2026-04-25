package com.lab.reservation.controller;

import com.lab.reservation.dto.*;
import com.lab.reservation.service.StatisticsService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController extends BaseController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 每日预约统计
     */
    @GetMapping("/reservation/daily")
    public ResponseResult<List<DailyReservationStatisticsDTO>> getDailyReservationStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<DailyReservationStatisticsDTO> statistics = 
            statisticsService.getDailyReservationStatistics(date);
        return success(statistics);
    }

    /**
     * 月度预约统计
     */
    @GetMapping("/reservation/monthly")
    public ResponseResult<List<MonthlyReservationStatisticsDTO>> getMonthlyReservationStatistics(
            @RequestParam String yearMonth) {
        List<MonthlyReservationStatisticsDTO> statistics = 
            statisticsService.getMonthlyReservationStatistics(yearMonth);
        return success(statistics);
    }

    /**
     * 学期预约统计
     */
    @GetMapping("/reservation/semester")
    public ResponseResult<List<SemesterReservationStatisticsDTO>> getSemesterReservationStatistics(
            @RequestParam String semester) {
        List<SemesterReservationStatisticsDTO> statistics = 
            statisticsService.getSemesterReservationStatistics(semester);
        return success(statistics);
    }

    /**
     * 实验室使用率统计
     */
    @GetMapping("/laboratory/usage")
    public ResponseResult<List<LaboratoryUsageStatisticsDTO>> getLaboratoryUsageStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<LaboratoryUsageStatisticsDTO> statistics = 
            statisticsService.getLaboratoryUsageStatistics(startDate, endDate);
        return success(statistics);
    }

    /**
     * 设备使用统计
     */
    @GetMapping("/equipment/usage")
    public ResponseResult<List<EquipmentUsageStatisticsDTO>> getEquipmentUsageStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EquipmentUsageStatisticsDTO> statistics = 
            statisticsService.getEquipmentUsageStatistics(startDate, endDate);
        return success(statistics);
    }

    /**
     * 用户活跃度统计
     */
    @GetMapping("/user/activity")
    public ResponseResult<List<UserActivityStatisticsDTO>> getUserActivityStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<UserActivityStatisticsDTO> statistics = 
            statisticsService.getUserActivityStatistics(startDate, endDate);
        return success(statistics);
    }

    /**
     * 导出统计报表
     */
    @PostMapping("/export")
    @PreAuthorize("hasRole('ADMIN')")
    public void exportStatistics(
            @Valid @RequestBody ExportRequestDTO dto,
            HttpServletResponse response) {
        try {
            statisticsService.exportStatistics(dto, response);
        } catch (Exception e) {
            logger.error("导出统计报表失败", e);
            throw new com.lab.reservation.exception.BusinessException("EXPORT_FAILED", "导出失败：" + e.getMessage());
        }
    }

    /**
     * 仪表板数据
     */
    @GetMapping("/dashboard")
    public ResponseResult<DashboardStatisticsDTO> getDashboardStatistics() {
        DashboardStatisticsDTO statistics = statisticsService.getDashboardStatistics();
        return success(statistics);
    }
}

