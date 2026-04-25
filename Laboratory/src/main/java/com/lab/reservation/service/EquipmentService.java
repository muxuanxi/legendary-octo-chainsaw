package com.lab.reservation.service;

import com.lab.reservation.dto.*;
import com.lab.reservation.entity.*;
import com.lab.reservation.exception.BusinessException;
import com.lab.reservation.repository.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备服务类
 * 
 * @author System
 */
@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentBorrowRepository equipmentBorrowRepository;
    private final EquipmentRepairRepository equipmentRepairRepository;
    private final LaboratoryRepository laboratoryRepository;
    private final UserRepository userRepository;

    public EquipmentService(EquipmentRepository equipmentRepository,
                           EquipmentBorrowRepository equipmentBorrowRepository,
                           EquipmentRepairRepository equipmentRepairRepository,
                           LaboratoryRepository laboratoryRepository,
                           UserRepository userRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentBorrowRepository = equipmentBorrowRepository;
        this.equipmentRepairRepository = equipmentRepairRepository;
        this.laboratoryRepository = laboratoryRepository;
        this.userRepository = userRepository;
    }

    /**
     * 登记设备（管理员）
     */
    @Transactional
    @SuppressWarnings("null")
    public EquipmentDetailDTO createEquipment(EquipmentCreateDTO dto) {
        // 检查设备编号唯一性
        if (equipmentRepository.existsByEquipmentNumberAndDeletedFalse(dto.getEquipmentNumber())) {
            throw new BusinessException("EQUIPMENT_NUMBER_EXISTS", "设备编号已存在");
        }

        // 检查实验室是否存在
        Laboratory laboratory = laboratoryRepository.findById(dto.getLabId())
            .filter(l -> !l.getDeleted())
            .orElseThrow(() -> new BusinessException("LAB_NOT_FOUND", "实验室不存在"));

        Equipment equipment = new Equipment();
        equipment.setLaboratory(laboratory);
        equipment.setEquipmentName(dto.getEquipmentName());
        equipment.setEquipmentModel(dto.getEquipmentModel());
        equipment.setEquipmentNumber(dto.getEquipmentNumber());
        equipment.setQuantity(dto.getQuantity());
        equipment.setAvailableQuantity(dto.getQuantity()); // 初始可用数量等于总数量
        equipment.setPurchaseDate(dto.getPurchaseDate());
        equipment.setWarrantyPeriod(dto.getWarrantyPeriod());
        equipment.setDescription(dto.getDescription());
        equipment.setStatus(1); // 正常
        equipment.setDeleted(false);

        equipment = equipmentRepository.save(equipment);
        return convertToDetailDTO(equipment);
    }

    /**
     * 查询设备列表
     */
    public List<EquipmentDetailDTO> getEquipmentList(Long labId, String equipmentName, Integer status) {
        Specification<Equipment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 实验室ID查询
            if (labId != null) {
                predicates.add(cb.equal(root.get("laboratory").get("id"), labId));
            }
            
            // 设备名称模糊查询
            if (equipmentName != null && !equipmentName.trim().isEmpty()) {
                predicates.add(cb.like(root.get("equipmentName"), "%" + equipmentName + "%"));
            }
            
            // 状态查询
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        List<Equipment> equipmentList = equipmentRepository.findAll(spec);
        return equipmentList.stream()
            .map(this::convertToDetailDTO)
            .collect(Collectors.toList());
    }

    /**
     * 获取设备详情
     */
    public EquipmentDetailDTO getEquipmentById(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "设备ID不能为空");
        }
        Equipment equipment = equipmentRepository.findById(id)
            .filter(e -> !e.getDeleted())
            .orElseThrow(() -> new BusinessException("EQUIPMENT_NOT_FOUND", "设备不存在"));
        
        return convertToDetailDTO(equipment);
    }

    /**
     * 修改设备信息（管理员）
     */
    @Transactional
    @SuppressWarnings("null")
    public EquipmentDetailDTO updateEquipment(Long id, EquipmentUpdateDTO dto) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "设备ID不能为空");
        }
        Equipment equipment = equipmentRepository.findById(id)
            .filter(e -> !e.getDeleted())
            .orElseThrow(() -> new BusinessException("EQUIPMENT_NOT_FOUND", "设备不存在"));

        if (dto.getEquipmentName() != null) {
            equipment.setEquipmentName(dto.getEquipmentName());
        }
        if (dto.getEquipmentModel() != null) {
            equipment.setEquipmentModel(dto.getEquipmentModel());
        }
        if (dto.getQuantity() != null) {
            // 更新数量时，需要调整可用数量
            int quantityDiff = dto.getQuantity() - equipment.getQuantity();
            equipment.setQuantity(dto.getQuantity());
            equipment.setAvailableQuantity(Math.max(0, equipment.getAvailableQuantity() + quantityDiff));
        }
        if (dto.getStatus() != null) {
            equipment.setStatus(dto.getStatus());
        }
        if (dto.getPurchaseDate() != null) {
            equipment.setPurchaseDate(dto.getPurchaseDate());
        }
        if (dto.getWarrantyPeriod() != null) {
            equipment.setWarrantyPeriod(dto.getWarrantyPeriod());
        }
        if (dto.getDescription() != null) {
            equipment.setDescription(dto.getDescription());
        }

        equipment = equipmentRepository.save(equipment);
        return convertToDetailDTO(equipment);
    }

    /**
     * 删除设备（管理员，软删除）
     */
    @Transactional
    public void deleteEquipment(Long id) {
        if (id == null) {
            throw new BusinessException("INVALID_ID", "设备ID不能为空");
        }
        Equipment equipment = equipmentRepository.findById(id)
            .filter(e -> !e.getDeleted())
            .orElseThrow(() -> new BusinessException("EQUIPMENT_NOT_FOUND", "设备不存在"));

        equipment.setDeleted(true);
        equipmentRepository.save(equipment);
    }

    /**
     * 借用设备
     */
    @Transactional
    public EquipmentBorrowRecordDTO borrowEquipment(EquipmentBorrowDTO dto, String username) {
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Long equipmentId = dto.getEquipmentId();
        if (equipmentId == null) {
            throw new BusinessException("INVALID_EQUIPMENT_ID", "设备ID不能为空");
        }
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .filter(e -> !e.getDeleted())
            .orElseThrow(() -> new BusinessException("EQUIPMENT_NOT_FOUND", "设备不存在"));

        // 检查设备状态
        if (equipment.getStatus() != 1) {
            throw new BusinessException("EQUIPMENT_NOT_AVAILABLE", "设备不可用");
        }

        // 检查可用数量
        if (equipment.getAvailableQuantity() <= 0) {
            throw new BusinessException("EQUIPMENT_OUT_OF_STOCK", "设备库存不足");
        }

        // 检查时间有效性
        if (dto.getBorrowTime().isAfter(dto.getExpectedReturnTime())) {
            throw new BusinessException("INVALID_TIME", "借用时间不能晚于预计归还时间");
        }

        // 检查时间冲突（借用中状态）
        List<EquipmentBorrow> activeBorrows = equipmentBorrowRepository.findActiveBorrowsByEquipmentAndTimeRange(
            dto.getEquipmentId(),
            dto.getBorrowTime(),
            dto.getExpectedReturnTime()
        );
        if (!activeBorrows.isEmpty()) {
            throw new BusinessException("TIME_CONFLICT", "该时间段设备已被借用");
        }

        // 创建借用记录
        EquipmentBorrow borrow = new EquipmentBorrow();
        borrow.setEquipment(equipment);
        borrow.setUser(user);
        borrow.setBorrowTime(dto.getBorrowTime());
        borrow.setExpectedReturnTime(dto.getExpectedReturnTime());
        borrow.setBorrowPurpose(dto.getBorrowPurpose());
        borrow.setStatus(0); // 借用中
        borrow.setDeleted(false);

        borrow = equipmentBorrowRepository.save(borrow);

        // 减少可用数量
        equipment.setAvailableQuantity(equipment.getAvailableQuantity() - 1);
        equipmentRepository.save(equipment);

        return convertBorrowToRecordDTO(borrow);
    }

    /**
     * 归还设备
     */
    @Transactional
    public void returnEquipment(Long borrowId, String username) {
        if (borrowId == null) {
            throw new BusinessException("INVALID_ID", "借用ID不能为空");
        }
        EquipmentBorrow borrow = equipmentBorrowRepository.findById(borrowId)
            .filter(b -> !b.getDeleted())
            .orElseThrow(() -> new BusinessException("BORROW_NOT_FOUND", "借用记录不存在"));

        // 检查是否为当前用户的借用
        User user = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));
        
        if (!borrow.getUser().getId().equals(user.getId())) {
            throw new BusinessException("PERMISSION_DENIED", "无权归还此设备");
        }

        // 检查状态
        if (borrow.getStatus() != 0) {
            throw new BusinessException("BORROW_ALREADY_RETURNED", "设备已归还");
        }

        // 更新归还时间
        borrow.setActualReturnTime(LocalDateTime.now());
        borrow.setStatus(1); // 已归还
        equipmentBorrowRepository.save(borrow);

        // 增加可用数量
        Equipment equipment = borrow.getEquipment();
        equipment.setAvailableQuantity(equipment.getAvailableQuantity() + 1);
        equipmentRepository.save(equipment);
    }

    /**
     * 登记维修记录（管理员）
     */
    @Transactional
    public void createRepairRecord(EquipmentRepairDTO dto, String username) {
        User repairPerson = userRepository.findByUsernameAndDeletedFalse(username)
            .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "用户不存在"));

        Long equipmentId = dto.getEquipmentId();
        if (equipmentId == null) {
            throw new BusinessException("INVALID_EQUIPMENT_ID", "设备ID不能为空");
        }
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .filter(e -> !e.getDeleted())
            .orElseThrow(() -> new BusinessException("EQUIPMENT_NOT_FOUND", "设备不存在"));

        EquipmentRepair repair = new EquipmentRepair();
        repair.setEquipment(equipment);
        repair.setRepairPerson(repairPerson.getRealName() != null ? 
            repairPerson.getRealName() : repairPerson.getUsername());
        repair.setRepairTime(LocalDateTime.now());
        repair.setRepairDescription(dto.getRepairDescription());
        repair.setRepairCost(dto.getRepairCost() != null ? dto.getRepairCost() : BigDecimal.ZERO);
        repair.setStatus(0); // 维修中
        repair.setDeleted(false);

        equipmentRepairRepository.save(repair);

        // 更新设备状态为维修中
        equipment.setStatus(2); // 维修中
        equipmentRepository.save(equipment);
    }

    /**
     * 查询借用记录
     */
    public List<EquipmentBorrowRecordDTO> getBorrowRecords(Long userId, Long equipmentId, 
                                                           LocalDate startDate, LocalDate endDate) {
        Specification<EquipmentBorrow> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            // 未删除
            predicates.add(cb.equal(root.get("deleted"), false));
            
            // 用户ID查询
            if (userId != null) {
                predicates.add(cb.equal(root.get("user").get("id"), userId));
            }
            
            // 设备ID查询
            if (equipmentId != null) {
                predicates.add(cb.equal(root.get("equipment").get("id"), equipmentId));
            }
            
            // 开始日期筛选
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("borrowTime"), startDate.atStartOfDay()));
            }
            
            // 结束日期筛选
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("borrowTime"), endDate.atTime(23, 59, 59)));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        
        List<EquipmentBorrow> borrows = equipmentBorrowRepository.findAll(spec);
        return borrows.stream()
            .map(this::convertBorrowToRecordDTO)
            .collect(Collectors.toList());
    }

    /**
     * 设备使用统计
     */
    public List<EquipmentStatisticsDTO> getEquipmentStatistics(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        // 获取所有未删除的设备
        List<Equipment> equipmentList = equipmentRepository.findAll()
            .stream()
            .filter(e -> !e.getDeleted())
            .collect(Collectors.toList());

        List<EquipmentStatisticsDTO> result = new ArrayList<>();

        for (Equipment equipment : equipmentList) {
            EquipmentStatisticsDTO dto = new EquipmentStatisticsDTO();
            dto.setEquipmentId(equipment.getId());
            dto.setEquipmentName(equipment.getEquipmentName());
            dto.setEquipmentNumber(equipment.getEquipmentNumber());

            // 统计借用次数
            Long borrowCount = equipmentBorrowRepository.countBorrowsByEquipmentAndDateRange(
                equipment.getId(), startDateTime, endDateTime);
            dto.setBorrowCount(borrowCount != null ? borrowCount : 0L);

            // 统计维修次数
            Long repairCount = equipmentRepairRepository.countRepairsByEquipmentAndDateRange(
                equipment.getId(), startDateTime, endDateTime);
            dto.setRepairCount(repairCount != null ? repairCount : 0L);

            // 统计总维修费用
            BigDecimal totalRepairCost = equipmentRepairRepository.sumRepairCostByEquipmentAndDateRange(
                equipment.getId(), startDateTime, endDateTime);
            dto.setTotalRepairCost(totalRepairCost != null ? totalRepairCost : BigDecimal.ZERO);

            result.add(dto);
        }

        return result;
    }

    /**
     * 转换为EquipmentDetailDTO
     */
    private EquipmentDetailDTO convertToDetailDTO(Equipment equipment) {
        EquipmentDetailDTO dto = new EquipmentDetailDTO();
        dto.setId(equipment.getId());
        dto.setLabId(equipment.getLaboratory().getId());
        dto.setLabName(equipment.getLaboratory().getLabName());
        dto.setEquipmentName(equipment.getEquipmentName());
        dto.setEquipmentModel(equipment.getEquipmentModel());
        dto.setEquipmentNumber(equipment.getEquipmentNumber());
        dto.setQuantity(equipment.getQuantity());
        dto.setAvailableQuantity(equipment.getAvailableQuantity());
        dto.setStatus(equipment.getStatus());
        dto.setPurchaseDate(equipment.getPurchaseDate());
        dto.setWarrantyPeriod(equipment.getWarrantyPeriod());
        dto.setDescription(equipment.getDescription());
        if (equipment.getCreateTime() != null) {
            dto.setCreateTime(equipment.getCreateTime().toString());
        }
        return dto;
    }

    /**
     * 转换为EquipmentBorrowRecordDTO
     */
    private EquipmentBorrowRecordDTO convertBorrowToRecordDTO(EquipmentBorrow borrow) {
        EquipmentBorrowRecordDTO dto = new EquipmentBorrowRecordDTO();
        dto.setId(borrow.getId());
        dto.setEquipmentId(borrow.getEquipment().getId());
        dto.setEquipmentName(borrow.getEquipment().getEquipmentName());
        dto.setEquipmentNumber(borrow.getEquipment().getEquipmentNumber());
        dto.setUserId(borrow.getUser().getId());
        dto.setUserName(borrow.getUser().getRealName() != null ? 
            borrow.getUser().getRealName() : borrow.getUser().getUsername());
        dto.setBorrowTime(borrow.getBorrowTime());
        dto.setExpectedReturnTime(borrow.getExpectedReturnTime());
        dto.setActualReturnTime(borrow.getActualReturnTime());
        dto.setStatus(borrow.getStatus());
        dto.setBorrowPurpose(borrow.getBorrowPurpose());
        dto.setRemark(borrow.getRemark());
        if (borrow.getCreateTime() != null) {
            dto.setCreateTime(borrow.getCreateTime().toString());
        }
        return dto;
    }
}

