

package com.example.smartpark.mapper;

import com.example.smartpark.model.entity.Booking;
import com.example.smartpark.dto.response.BookingResponse;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(source = "slot.id", target = "slotId")
    @Mapping(source = "slot.code", target = "slotCode")

    @Mapping(source = "vehicle.plateNumber",
             target = "vehiclePlateNumber")

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.fullName", target = "userName")

    @Mapping(source = "status", target = "status")
    @Mapping(source = "paymentStatus", target = "paymentStatus")

    BookingResponse toResponse(Booking booking);
}
