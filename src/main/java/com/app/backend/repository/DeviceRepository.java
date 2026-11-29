package com.app.backend.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.app.backend.entity.Device;

import java.util.List;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Integer> {
    Boolean existsBySerial(String serial);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Device r where r.id in :deviceIds ORDER BY r.id")
    List<Device> findByIdForUpdate(@Param("deviceIds") List<Integer> deviceIds);

    @Query(
            value = "SELECT device_id AS \"deviceId\", device_name AS \"deviceName\", " +
                    "tracking_type AS \"trackingType\", available_quantity AS \"availableQuantity\" " +
                    "FROM list_device_quantity_available_by_time( " +
                    "CAST(:p_start AS timestamp)" +
                    ",CAST(:p_device_id AS integer[])" +
                    ",CAST(:p_end_time AS timestamp)" +
                    ",CAST(:p_id_exception AS integer))",
            nativeQuery = true
    )
    List<AvailableDeviceRow> findAllQuantityAvailable(
            @Param("p_start") String p_start,
            @Param("p_device_id") String p_device_id,
            @Param("p_end_time") String p_end_time,
            @Param("p_id_exception") Integer idException
    );

    interface AvailableDeviceRow {
        Integer getDeviceId();
        String getDeviceName();
        String getTrackingType();
        Long getAvailableQuantity();
    }
}
