package me.nipun.primevetclinic.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Booking {
    private String userId;
    private String pet_id;
    private String pet_name;
    private String booking_id;
    private String booking_type;
    private String booking_date;
    private String booking_time;
    private String booing_status;
}
