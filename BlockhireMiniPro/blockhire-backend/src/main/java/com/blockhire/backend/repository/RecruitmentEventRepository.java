package com.blockhire.backend.repository;

import com.blockhire.backend.entity.RecruitmentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecruitmentEventRepository extends JpaRepository<RecruitmentEvent, Long> {
    List<RecruitmentEvent> findByApplicationId(Long applicationId);
}