package com.app.backend.repository;

import com.app.backend.entity.Job;
import com.app.backend.entity.enumm.JobStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Job> findAllByStatus(JobStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Override
    Optional<Job> findById(UUID uuid);

    @Modifying
    @Transactional
    @Query("""
    UPDATE Job j
    SET j.status = :status 
    WHERE j.id = :id AND j.status in ('PENDING', 'FAILED') and j.retryCount < j.maxRetry
    """)
    int updateJobProcessing(
            @Param("id") UUID id,  @Param("status") JobStatus status//processing
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE Job j
    SET j.status = :status
    WHERE j.id = :id AND j.status = 'PROCESSING'
    """)
    int updateJobSuccess(
            @Param("id") UUID id,  @Param("status") JobStatus status//done
    );

    @Modifying
    @Transactional
    @Query("""
    UPDATE Job j
    SET j.status = :status, j.retryCount = j.retryCount + 1
    WHERE j.id = :id AND (j.status = 'PENDING' or  (j.status = 'FAILED'))
    """)
    int updateJobFail(
            @Param("id") UUID id,
            @Param("status") JobStatus status // failed
    );

//    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "select j from Job j where j.status = 'PENDING' or (j.status = 'FAILED' and j.retryCount < j.maxRetry)")
    List<Job> findAllNotCompleted();
}
