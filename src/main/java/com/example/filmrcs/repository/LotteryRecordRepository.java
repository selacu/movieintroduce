package com.example.filmrcs.repository;

import com.example.filmrcs.entity.LotteryRecord;
import com.example.filmrcs.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotteryRecordRepository extends JpaRepository<LotteryRecord, Long> {
    List<LotteryRecord> findByUserOrderByCreatedAtDesc(User user);
}
