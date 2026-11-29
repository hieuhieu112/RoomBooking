package com.app.backend.scheduler;


import com.app.backend.entity.Booking;
import com.app.backend.entity.Job;
import com.app.backend.entity.Room;
import com.app.backend.entity.User;
import com.app.backend.entity.enumm.JobStatus;
import com.app.backend.entity.enumm.JobType;
import com.app.backend.entity.enumm.NotificationType;
import com.app.backend.redis.NotificationEvent;
import com.app.backend.redis.NotificationPublisher;
import com.app.backend.service.AuthContextService;
import com.app.backend.service.intf.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class Scheduler {
    private final JobService jobService;

    @Scheduled(fixedDelay = 15000)
    public void processJobs() {
        // lock
        List<Job> jobList = jobService.findAllNotCompleted();

        for(Job jobEntity: jobList){
            try {
                jobService.handleJob(jobEntity);
            }
            catch (Exception exception){

                jobService.handleJobError(jobEntity, exception);
            }

        }
//        jobService.handleCurrJob();
//        List<Job> jobList = jobService.findAllNotCompleted();
//
//        for(Job job: jobList){
//            jobService.handleJob(job);
//        }

    }

}
