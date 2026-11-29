package com.app.backend.service.impl;

import com.app.backend.dtos.internal.JobBooking;
import com.app.backend.dtos.internal.JobRoom;
import com.app.backend.dtos.internal.JobUserAccount;
import com.app.backend.entity.Booking;
import com.app.backend.entity.Job;
import com.app.backend.entity.Room;
import com.app.backend.entity.User;
import com.app.backend.entity.enumm.JobStatus;
import com.app.backend.entity.enumm.JobType;
import com.app.backend.entity.enumm.NotificationType;
import com.app.backend.exception.CommonException;
import com.app.backend.exception.ErrorCode;
import com.app.backend.redis.NotificationEvent;
import com.app.backend.redis.NotificationPublisher;
import com.app.backend.repository.JobRepository;
import com.app.backend.service.intf.BookingService;
import com.app.backend.service.intf.JobService;
import com.app.backend.service.intf.ManagerGroupService;
import com.app.backend.service.intf.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class JobServiceImpl implements JobService {
    private final JobRepository jobRepository;
//    private final BookingService bookingService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;
//    private final Cache

    public JobServiceImpl(JobRepository jobRepository, NotificationService notificationService, ObjectMapper objectMapper) {
        this.jobRepository = jobRepository;
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    @Override
    public Job bookingSaveNotify(JobBooking booking) {
        Job job = new Job();
        try{
            job.setType(JobType.BOOKING_NOTIFY_EMAIL);
            job.setStatus(JobStatus.PENDING);

            String json = objectMapper.writeValueAsString(booking);
            job.setPayload(json);
            Job jobSaved = jobRepository.save(job);
            return jobSaved;
        }
        catch (JsonProcessingException exception){
            throw  new CommonException(ErrorCode.VALIDATION);
        }

    }

    @Override
    public List<Job> findAllById(Set<UUID> jobIds) {
        return jobRepository.findAllById(jobIds);
    }

    @Override
    public List<Job> findAllByStatus(JobStatus status) {
        return jobRepository.findAllByStatus(status);
    }


    @Override
    public List<Job> findAllNotCompleted() {
        return jobRepository.findAllNotCompleted();
    }

    @Override
    public Job save(Job job){
        return jobRepository.save(job);

    }

//    @Override
//    public void handleCurrJob(){
//        List<Job> jobList = findAllNotCompleted();
//
//        for(Job job: jobList){
//            handleJob(job);
//        }
//    }

    @Override
    @Transactional
    public void handleJob(Job jobSend){
        Job jobEntity = jobRepository.findById(jobSend.getId()).orElseThrow();
        if(updateJobProcessing(jobEntity) == 1){
            executeJob(jobEntity);
            updateJobSuccess(jobEntity);
        }

//        if(jobEntity.getStatus().equals(JobStatus.PENDING) ||
//                (jobEntity.getStatus().equals(JobStatus.FAILED) && jobEntity.getRetryCount() < jobEntity.getMaxRetry())
//        ){
//            jobEntity.setStatus(JobStatus.PROCESSING);
//            save(jobEntity);
//            executeJob(jobEntity);
//            jobEntity.setStatus(JobStatus.DONE);
//            save(jobEntity);
//        }
    }

    @Override
    public int updateJobProcessing(Job job) {
        return jobRepository.updateJobProcessing(job.getId(), JobStatus.PROCESSING);
    }

    @Override
    public int updateJobSuccess(Job job) {
        return jobRepository.updateJobSuccess(job.getId(), JobStatus.DONE);
    }

    @Override
    public int updateJobError(Job job) {
        return jobRepository.updateJobFail(job.getId(), JobStatus.FAILED);
    }


    @Override
    @Transactional
    public void handleJobError(Job jobSend, Exception exception){
        Job jobEntity = jobRepository.findById(jobSend.getId()).orElseThrow();


        if(updateJobError(jobEntity) == 1){
            log.error("Job execution failed. jobId={}, type={}, attempt={}",
                    jobEntity.getId(), jobEntity.getType(), jobEntity.getRetryCount(), exception);
        }
//        jobEntity.setStatus(JobStatus.FAILED);
//        jobEntity.setRetryCount(jobEntity.getRetryCount() + 1);
//        log.error("Job execution failed. jobId={}, type={}, attempt={}",
//                jobEntity.getId(), jobEntity.getType(), jobEntity.getRetryCount(), exception);
//
//        save(jobEntity);
    }

    private void executeJob(Job job){

        if (job.getType() == JobType.BOOKING_NOTIFY_EMAIL) {
            try{
                JobBooking booking= objectMapper.readValue(job.getPayload(), JobBooking.class);
                handleBookingNotifyEmail(booking);
            }
            catch (JsonProcessingException exception){
                throw  new CommonException(ErrorCode.VALIDATION);
            }
        }

    }

    private void handleBookingNotifyEmail(JobBooking booking){
        //Room room, List<User> recevier, Integer id


        JobRoom room = booking.getRoom();

        List<JobUserAccount> recevierUsername = room.getManagerUsername();

        for(JobUserAccount userAccount: recevierUsername){
            notificationService.createFromEvent(NotificationEvent.builder()
                    .userId(userAccount.getId())
                    .userCreatedId(booking.getUserCreatedId())
                    .type(NotificationType.CREATE_BOOKING)
                    .title("Phòng "+ room.getName()+ "-" + room.getId() + "có yêu cầu đặt phòng")
                    .username(userAccount.getUsername())
                    .content("Người dùng " + booking.getUserUsing().getUsername() + " - " + booking.getUserUsing().getEmail()
                            + " đã yêu cầu đặt phòng " + room.getName()+ "-" + room.getId() + " ở tòa nhà " + room.getHouseName())
                    .referenceId(booking.getId().longValue())
                    .build());
//            notificationService.create(u.getId(), u.getUsername(), NotificationType.CREATE_BOOKING, "Phòng "+ room.getName()+ "-" + room.getId() + "có yêu cầu đặt phòng");
//            notificationPublisher.sendMessage(NotificationEvent.builder()
//                    .userId(u.getId())
//                    .type(NotificationType.CREATE_BOOKING)
//                    .title("Phòng "+ room.getName()+ "-" + room.getId() + "có yêu cầu đặt phòng")
//                    .username(u.getUsername())
//                    .content("Người dùng " + booking.getUserUsing().getUsername() + " - " + booking.getUserUsing().getEmail()
//                            + " đã yêu cầu đặt phòng " + room.getName()+ "-" + room.getId() + " ở tòa nhà " + room.getHouse().getName())
//                    .referenceId(bookingId.longValue())
//                    .build());
        }

    }
}
