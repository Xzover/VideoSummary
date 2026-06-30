package com.videosummary.model.repository;

import com.videosummary.model.entity.SummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SummaryRepository extends JpaRepository<SummaryEntity, String> {

    List<SummaryEntity> findAllByOrderByCreatedAtDesc();
}
