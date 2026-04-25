package com.lab.reservation.controller;

import com.lab.reservation.dto.*;
import com.lab.reservation.service.EquipmentService;
import com.lab.reservation.utils.ResponseResult;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 设备控制器
 * 
 * @author System
 */
@RestController
@RequestMapping("/api/equipments")
public class EquipmentController extends BaseController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    /**
     * 登记设备（管理员）
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<EquipmentDetailDTO> createEquipment(
            @Valid @RequestBody EquipmentCreateDTO dto) {
        EquipmentDetailDTO equipment = equipmentService.createEquipment(dto);
        return success("设备登记成功", equipment);
    }

    /**
     * 查询设备列表
     */
    @GetMapping
    public ResponseResult<List<EquipmentDetailDTO>> getEquipmentList(
            @RequestParam(required = false) Long labId,
            @RequestParam(required = false) String equipmentName,
            @RequestParam(required = false) Integer status) {
        List<EquipmentDetailDTO> equipmentList = equipmentService.getEquipmentList(
            labId, equipmentName, status);
        return success(equipmentList);
    }

    /**
     * 获取设备详情
     */
    @GetMapping("/{id}")
    public ResponseResult<EquipmentDetailDTO> getEquipmentById(@PathVariable Long id) {
        EquipmentDetailDTO equipment = equipmentService.getEquipmentById(id);
        return success(equipment);
    }

    /**
     * 修改设备信息（管理员）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<EquipmentDetailDTO> updateEquipment(
            @PathVariable Long id,
            @Valid @RequestBody EquipmentUpdateDTO dto) {
        EquipmentDetailDTO equipment = equipmentService.updateEquipment(id, dto);
        return success("设备信息修改成功", equipment);
    }

    /**
     * 删除设备（管理员）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return success("设备删除成功", null);
    }

    /**
     * 借用设备
     */
    @PostMapping("/borrow")
    public ResponseResult<EquipmentBorrowRecordDTO> borrowEquipment(
            Authentication authentication,
            @Valid @RequestBody EquipmentBorrowDTO dto) {
        String username = authentication.getName();
        EquipmentBorrowRecordDTO borrow = equipmentService.borrowEquipment(dto, username);
        return success("设备借用成功", borrow);
    }

    /**
     * 归还设备
     */
    @PutMapping("/return/{borrowId}")
    public ResponseResult<Void> returnEquipment(
            Authentication authentication,
            @PathVariable Long borrowId) {
        String username = authentication.getName();
        equipmentService.returnEquipment(borrowId, username);
        return success("设备归还成功", null);
    }

    /**
     * 登记维修记录（管理员）
     */
    @PostMapping("/repair")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseResult<Void> createRepairRecord(
            Authentication authentication,
            @Valid @RequestBody EquipmentRepairDTO dto) {
        String username = authentication.getName();
        equipmentService.createRepairRecord(dto, username);
        return success("维修记录登记成功", null);
    }

    /**
     * 查询借用记录
     */
    @GetMapping("/borrow/records")
    public ResponseResult<List<EquipmentBorrowRecordDTO>> getBorrowRecords(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EquipmentBorrowRecordDTO> records = equipmentService.getBorrowRecords(
            userId, equipmentId, startDate, endDate);
        return success(records);
    }

    /**
     * 设备使用统计
     */
    @GetMapping("/statistics")
    public ResponseResult<List<EquipmentStatisticsDTO>> getEquipmentStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<EquipmentStatisticsDTO> statistics = equipmentService.getEquipmentStatistics(
            startDate, endDate);
        return success(statistics);
    }
}

