package com.app.backend.dtos.internal;

import com.app.backend.entity.DeviceBorrowDetail;
import com.app.backend.entity.Room;
import com.app.backend.entity.User;
import com.app.backend.entity.baseEntity.BaseEntity;
import com.app.backend.entity.enumm.BookingStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobBooking{
    private Integer id;
    private  String note;
    private String reason;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private JobUserAccount userUsing;
//    private List<DeviceBorrowDetail> deviceBorrowDetail;
    // internal - room - contain manager, json
    private JobRoom room;



    private Integer userCreatedId;
//    private String createdUsername;

//    private LocalDateTime actualEndTime;
//    private BookingStatus status =BookingStatus.INPROCESS;
//    private User userApproved;

}
