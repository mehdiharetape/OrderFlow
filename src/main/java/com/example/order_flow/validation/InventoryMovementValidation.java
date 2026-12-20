package com.example.order_flow.validation;

import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.InvalidMovementException;

public class InventoryMovementValidation {

    public static void createInventoryMovementValidation(CreateMovementDto dto){

        if (dto == null || dto.getReason() == null || dto.getCreatedAt() == null
                || dto.getPhysicalChange() == null || dto.getReservedChange() == null)
            throw new IllegalOrNullArgumentException();

        boolean hasOrder = dto.getOrderId() != null;
        int reserveAmount = dto.getReservedChange();
        int physicalAmount = dto.getPhysicalChange();

        boolean valid = switch (dto.getReason()){
            case RESERVATION -> hasOrder && physicalAmount == 0 && reserveAmount > 0;
            case CANCEL_RESERVATION -> hasOrder && physicalAmount == 0 && reserveAmount < 0;
            case INITIAL_STOCK -> !hasOrder && physicalAmount > 0 && reserveAmount == 0;
            case CHANGE_TOTAL_QUANTITY -> !hasOrder && physicalAmount != 0 && reserveAmount == 0;
        };

        if (!valid)
            throw new InvalidMovementException(
                    dto.getReason() + " movement has an invalid combination of order and amounts.");
    }
}
