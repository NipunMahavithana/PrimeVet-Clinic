package me.nipun.primevetclinic.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CategoryStore {
    private String categoryId;
    private String categoryName;
    private String imageUrl;
}
