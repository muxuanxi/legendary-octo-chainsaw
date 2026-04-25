package com.lab.reservation.repository;

import com.lab.reservation.entity.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * 基础Repository接口
 * 
 * @author System
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity, ID> 
        extends JpaRepository<T, ID>, JpaSpecificationExecutor<T> {
}

