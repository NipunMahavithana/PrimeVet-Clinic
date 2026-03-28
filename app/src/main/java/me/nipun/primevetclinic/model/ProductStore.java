package me.nipun.primevetclinic.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductStore {
    private String productId;
    private String title;
    private String categoryId;
    private String description;
    private List<String> images;
    private double price;
    private boolean status;
    private int stockCount;
}
