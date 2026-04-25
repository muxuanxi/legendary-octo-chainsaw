package com.lab.reservation.controller;

import com.lab.reservation.dto.*;
import com.lab.reservation.service.LaboratoryService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 实验室控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/laboratories")
public class LaboratoryController extends BaseController {

    private final LaboratoryService laboratoryService;

    public LaboratoryController(LaboratoryService laboratoryService) {
        this.laboratoryService = laboratoryService;
    }

    /**
     * 添加实验室（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<LaboratoryDetailDTO> createLaboratory(
            @Valid @RequestBody LaboratoryCreateDTO dto) {
        LaboratoryDetailDTO laboratory = laboratoryService.createLaboratory(dto);
        return success("添加成功", laboratory);
    }

    /**
     * 修改实验室信息（管理员）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<LaboratoryDetailDTO> updateLaboratory(
            @PathVariable Long id,
            @Valid @RequestBody LaboratoryUpdateDTO dto) {
        LaboratoryDetailDTO laboratory = laboratoryService.updateLaboratory(id, dto);
        return success("修改成功", laboratory);
    }

    /**
     * 删除实验室（管理员，软删除）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<String> deleteLaboratory(@PathVariable Long id) {
        laboratoryService.deleteLaboratory(id);
        return success("删除成功");
    }

    /**
     * 获取实验室详情
     */
    @GetMapping("/{id}")
    public ResponseResult<LaboratoryDetailDTO> getLaboratoryById(@PathVariable Long id) {
        LaboratoryDetailDTO laboratory = laboratoryService.getLaboratoryById(id);
        return success(laboratory);
    }

    /**
     * 分页查询实验室列表
     */
    @GetMapping
    public ResponseResult<Page<LaboratoryDetailDTO>> getLaboratoryList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String labName,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer status) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<LaboratoryDetailDTO> labPage = laboratoryService.getLaboratoryList(
            pageable, labName, location, status);
        return success(labPage);
    }

    /**
     * 查询可用实验室
     */
    @GetMapping("/available")
    public ResponseResult<List<LaboratoryDetailDTO>> getAvailableLaboratories(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) Integer capacity) {
        
        List<LaboratoryDetailDTO> laboratories = laboratoryService.getAvailableLaboratories(
            startTime, endTime, capacity);
        return success(laboratories);
    }

    /**
     * 获取实验室预约时间表
     */
    @GetMapping("/{id}/schedule")
    public ResponseResult<List<LaboratoryScheduleDTO>> getLaboratorySchedule(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        List<LaboratoryScheduleDTO> schedule = laboratoryService.getLaboratorySchedule(id, date);
        return success(schedule);
    }

    /**
     * 实验室使用统计（管理员）
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<List<LaboratoryStatisticsDTO>> getLaboratoryStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<LaboratoryStatisticsDTO> statistics = laboratoryService.getLaboratoryStatistics(
            startDate, endDate);
        return success(statistics);
    }
}

