package com.lab.reservation.repository;

import com.lab.reservation.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 设备Repository
 * 
 * @author System
 */
@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long>, JpaSpecificationExecutor<Equipment> {

    /**
     * 根据设备编号查询（未删除）
     */
    Optional<Equipment> findByEquipmentNumberAndDeletedFalse(String equipmentNumber);

    /**
     * 检查设备编号是否存在（未删除）
     */
    boolean existsByEquipmentNumberAndDeletedFalse(String equipmentNumber);
}

