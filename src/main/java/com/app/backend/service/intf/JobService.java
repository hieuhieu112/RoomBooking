package com.app.backend.service.intf;

import com.app.backend.dtos.internal.JobBooking;
import com.app.backend.entity.Booking;
import com.app.backend.entity.Job;
import com.app.backend.entity.enumm.JobStatus;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface JobService {
    public Job bookingSaveNotify(JobBooking booking);
    public List<Job> findAllById(Set<UUID> jobIds);
    public List<Job> findAllByStatus(JobStatus status);
    public List<Job> findAllNotCompleted();
    public Job save(Job job);
    void handleJob(Job job);
    int updateJobSuccess(Job job);
    int updateJobProcessing(Job job);
    int updateJobError(Job job);
    void handleJobError(Job job, Exception exception);
//    void handleCurrJob();
}
