package com.lab.reservation.service;

import com.lab.reservation.dto.*;
import com.lab.reservation.entity.Laboratory;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.exception.BusinessException;
import com.lab.reservation.repository.LaboratoryRepository;
import com.lab.reservation.repository.ReservationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 实验室服务类
 * 
 * @author System
 */
@Service
public class LaboratoryService {

    private final LaboratoryRepository laboratoryRepository;
    private final ReservationRepository reservationRepository;

    public LaboratoryService(LaboratoryRepository laboratoryRepository,
                            ReservationRepository reservationRepository) {
        this.laboratoryRepository = laboratoryRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * 添加实验室
     */
    @Transactional
    public LaboratoryDetailDTO createLaboratory(LaboratoryCreateDTO dto) {
        // 检查实验室编号唯一性
        if (laboratoryRepository.existsByLabNumberAndDeletedFalse(dto.getLabNumber())) {
            throw new BusinessException("LAB_NUMBER_EXISTS", "实验室编号已存在");
        }

        Laboratory laboratory = new Laboratory();
        laboratory.setLabName(dto.getLabName());
        laboratory.setLabNumber(dto.getLabNumber());
        laboratory.setCapacity(dto.getCapacity());
        laboratory.setLocation(dto.getLocation());
        laboratory.setOpenTime(dto.getOpenTime());
        laboratory.setCloseTime(dto.getCloseTime());
        laboratory.setEquipmentInfo(dto.getEquipmentInfo());
        laboratory.setDescription(dto.getDescription());
        laboratory.setStatus(1);
        laboratory.setDeleted(false);

        laboratory = Objects.requireNonNull(laboratoryRepository.save(laboratory), 
            "保存实验室失败");
        return convertToDetailDTO(laboratory);
    }

    /**
     * 修改实验室信息
     */
    @Transactional
    @SuppressWarnings("null")
    public LaboratoryDetailDTO updateLaboratory(Long id, LaboratoryUpdateDTO dto) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "实验室ID不能为空");
        }
        Laboratory laboratory = laboratoryRepository.findById(id)
            .filter(l -> !l.getDeleted())
            .orElseThrow(() -> new BusinessException("LAB_NOT_FOUND", "实验室不存在"));

        if (dto.getLabName() != null) {
            laboratory.setLabName(dto.getLabName());
        }
        if (dto.getCapacity() != null) {
            laboratory.setCapacity(dto.getCapacity());
        }
        if (dto.getLocation() != null) {
            laboratory.setLocation(dto.getLocation());
        }
        if (dto.getOpenTime() != null) {
            laboratory.setOpenTime(dto.getOpenTime());
        }
        if (dto.getCloseTime() != null) {
            laboratory.setCloseTime(dto.getCloseTime());
        }
        if (dto.getEquipmentInfo() != null) {
            laboratory.setEquipmentInfo(dto.getEquipmentInfo());
        }
        if (dto.getStatus() != null) {
            laboratory.setStatus(dto.getStatus());
        }
        if (dto.getDescription() != null) {
            laboratory.setDescription(dto.getDescription());
        }

        // Spring Data JPA 的 save 方法保证不会返回 null
        laboratory = laboratoryRepository.save(laboratory);
        return convertToDetailDTO(laboratory);
    }

    /**
     * 删除实验室（软删除）
     */
    @Transactional
    public void deleteLaboratory(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "实验室ID不能为空");
        }
        Laboratory laboratory = laboratoryRepository.findById(id)
            .filter(l -> !l.getDeleted())
            .orElseThrow(() -> new BusinessException("LAB_NOT_FOUND", "实验室不存在"));

        laboratory.setDeleted(true);
        laboratoryRepository.save(laboratory);
    }

    /**
     * 获取实验室详情
     */
    public LaboratoryDetailDTO getLaboratoryById(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "实验室ID不能为空");
        }
        Laboratory laboratory = laboratoryRepository.findById(id)
            .filter(l -> !l.getDeleted())
            .orElseThrow(() -> new BusinessException("LAB_NOT_FOUND", "实验室不存在"));

        return convertToDetailDTO(laboratory);
    }

    /**
     * 分页查询实验室列表
     */
    public Page<LaboratoryDetailDTO> getLaboratoryList(Pageable pageable, 
                                                       String labName, 
                                                       String location, 
                                                       Integer status) {
        if (pageable == null) {
            throw new BusinessException("INVALID_PAGEABLE", "分页参数不能为空");
        }
        Specification<Laboratory> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 实验室名称模糊查询
            if (labName != null && !labName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("labName"), "%" + labName + "%"));
            }
            
            // 位置模糊查询
            if (location != null && !location.trim().isEmpty()) {
                predicates.add(cb.like(root.get("location"), "%" + location + "%"));
            }
            
            // 状态查询
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        Page<Laboratory> labPage = laboratoryRepository.findAll(spec, pageable);
        return labPage.map(this::convertToDetailDTO);
    }

    /**
     * 查询可用实验室
     */
    public List<LaboratoryDetailDTO> getAvailableLaboratories(LocalDateTime startTime, 
                                                               LocalDateTime endTime, 
                                                               Integer capacity) {
        if (startTime.isAfter(endTime)) {
            throw new BusinessException("INVALID_TIME", "开始时间不能晚于结束时间");
        }

        List<Laboratory> laboratories = laboratoryRepository.findAvailableLaboratories(
            startTime, endTime, capacity != null ? capacity : 0
        );

        return laboratories.stream()
            .map(this::convertToDetailDTO)
            .collect(Collectors.toList());
    }

    /**
     * 获取实验室预约时间表
     */
    public List<LaboratoryScheduleDTO> getLaboratorySchedule(Long labId, LocalDate date) {
        if (labId == null) {
            throw new BusinessException("INVALID_ID", "实验室ID不能为空");
        }
        if (!laboratoryRepository.findById(labId)
            .filter(l -> !l.getDeleted())
            .isPresent()) {
            throw new BusinessException("LAB_NOT_FOUND", "实验室不存在");
        }

        List<Reservation> reservations = reservationRepository.findByLaboratoryIdAndDate(labId, date);

        return reservations.stream()
            .map(r -> {
                LaboratoryScheduleDTO dto = new LaboratoryScheduleDTO();
                dto.setStartTime(r.getStartTime());
                dto.setEndTime(r.getEndTime());
                dto.setStatus(r.getStatus());
                dto.setUserName(r.getUser().getRealName() != null ? r.getUser().getRealName() : r.getUser().getUsername());
                dto.setPurpose(r.getPurpose());
                return dto;
            })
            .collect(Collectors.toList());
    }

    /**
     * 实验室使用统计
     */
    public List<LaboratoryStatisticsDTO> getLaboratoryStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<Object[]> statistics = reservationRepository.getStatisticsByDateRange(startDateTime, endDateTime);
        List<LaboratoryStatisticsDTO> result = new ArrayList<>();

        for (Object[] stat : statistics) {
            Long labId = (Long) stat[0];
            Long count = (Long) stat[1];
            Long hours = stat[2] != null ? ((Number) stat[2]).longValue() : 0L;

            if (labId == null) {
                continue; // 跳过无效的统计记录
            }
            Laboratory lab = laboratoryRepository.findById(labId)
                .filter(l -> !l.getDeleted())
                .orElse(null);

            if (lab != null) {
                LaboratoryStatisticsDTO dto = new LaboratoryStatisticsDTO();
                dto.setLabId(labId);
                dto.setLabName(lab.getLabName());
                dto.setLabNumber(lab.getLabNumber());
                dto.setTotalReservations(count.intValue());
                dto.setTotalHours(hours);

                // 计算使用率（假设每天开放8小时）
                long totalDays = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
                long totalAvailableHours = totalDays * 8; // 假设每天8小时
                double usageRate = totalAvailableHours > 0 ? (hours.doubleValue() / totalAvailableHours) * 100 : 0.0;
                dto.setUsageRate(Math.min(usageRate, 100.0));

                result.add(dto);
            }
        }

        return result;
    }

    /**
     * 转换为LaboratoryDetailDTO
     */
    private LaboratoryDetailDTO convertToDetailDTO(Laboratory laboratory) {
        LaboratoryDetailDTO dto = new LaboratoryDetailDTO();
        dto.setId(laboratory.getId());
        dto.setLabName(laboratory.getLabName());
        dto.setLabNumber(laboratory.getLabNumber());
        dto.setCapacity(laboratory.getCapacity());
        dto.setLocation(laboratory.getLocation());
        dto.setOpenTime(laboratory.getOpenTime());
        dto.setCloseTime(laboratory.getCloseTime());
        dto.setEquipmentInfo(laboratory.getEquipmentInfo());
        dto.setStatus(laboratory.getStatus());
        dto.setDescription(laboratory.getDescription());

        if (laboratory.getAdmin() != null) {
            dto.setAdminId(laboratory.getAdmin().getId());
            dto.setAdminName(laboratory.getAdmin().getRealName() != null ? 
                laboratory.getAdmin().getRealName() : laboratory.getAdmin().getUsername());
        }

        // 生成可用时间信息
        if (laboratory.getOpenTime() != null && laboratory.getCloseTime() != null) {
            dto.setAvailableTime(laboratory.getOpenTime().format(DateTimeFormatter.ofPattern("HH:mm")) + 
                               " - " + 
                               laboratory.getCloseTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        }

        return dto;
    }
}

