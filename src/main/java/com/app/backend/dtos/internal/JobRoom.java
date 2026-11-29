package com.app.backend.dtos.internal;

import com.app.backend.entity.*;
import com.app.backend.entity.baseEntity.BaseEntity;
import com.app.backend.entity.enumm.RoomStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JobRoom {
    private Integer id;

    private String name;
    private String houseName;
    private List<JobUserAccount> managerUsername;

//    private ManagerGroup managerGroup;

//    private String location;
//    private Integer capacity;

//    private RoomStatus status;

//    private Integer cleaningDurationMinutes = 15;


//    private RoomType roomType;


//    private List<RoomImage> images;

//    private List<Booking> bookings;

//    public Boolean isValidStatus(){
//        return this.status.equals(RoomStatus.ACTIVE);
//    }
}
