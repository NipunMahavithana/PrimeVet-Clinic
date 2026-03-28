package me.nipun.primevetclinic.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {

    @Exclude
    private String documentId;

    private String orderId;
    private String userId;
    private double totalAmount;
    private String status;
    private Timestamp orderDate;
    private List<OrderItem> orderItems;
    private Address shippingAddress;




    @Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public static class OrderItem {

    private String orderId;
    private String productId;
    private double unitPrice;
    private int quantity;
    private List<OrderItem.Attribute> attributes;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Attribute {
        private String name;
        private String value;
    }

}

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public static class Address {
    private String name;
    private String email;
    private String contact;
    private String address;
}
}


