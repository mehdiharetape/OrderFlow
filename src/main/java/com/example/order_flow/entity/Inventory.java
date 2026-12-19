package com.example.order_flow.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("inventory")
@Getter
@Setter
@NoArgsConstructor
public class Inventory {

    @Id
    private Integer inventoryId;
    private Integer productId;
    private Integer totalQuantity;
    private Integer reservedQuantity;

    public Inventory(Integer inventoryId){
        this.inventoryId = inventoryId;
    }

}
