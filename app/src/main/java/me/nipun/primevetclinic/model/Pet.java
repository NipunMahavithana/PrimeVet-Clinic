package me.nipun.primevetclinic.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class Pet {
    private String userId;
    private String pet_id;
    private String pet_name;
    private String pet_type;
    private String pet_gender;
    private String pet_year;
    private String pet_month;
    private String pet_kg;
    private String pet_g;

}
