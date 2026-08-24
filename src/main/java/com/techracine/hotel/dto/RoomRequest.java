package com.techracine.hotel.dto;

import com.techracine.hotel.model.RoomStatus;
import com.techracine.hotel.model.RoomType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequest {

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotNull(message = "Room type is required")
    private RoomType roomType;

    @NotNull(message = "Nightly rate is required")
    @Positive(message = "Nightly rate must be positive")
    private BigDecimal nightlyRate;

    private RoomStatus status;

    private Integer capacity;

    private String floor;
}
