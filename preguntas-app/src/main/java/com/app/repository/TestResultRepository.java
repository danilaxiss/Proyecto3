package com.app.repository;

import com.app.entity.TestResult;
import com.app.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    Page<TestResult> findByUser(User user, Pageable pageable);

    List<TestResult> findByUserOrderByTestDateDesc(User user);

    Page<TestResult> findByUserIdOrderByTestDateDesc(Long userId, Pageable pageable);

    @Query("SELECT AVG(t.score) FROM TestResult t WHERE t.user.id = :userId")
    Double findAverageScoreByUserId(@Param("userId") Long userId);

    long countByUserId(Long userId);
}
