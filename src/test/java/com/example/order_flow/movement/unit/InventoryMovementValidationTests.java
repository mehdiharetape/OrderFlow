package com.example.order_flow.movement.unit;

import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.exceptions.IllegalOrNullArgumentException;
import com.example.order_flow.exceptions.InvalidMovementException;
import com.example.order_flow.validation.InventoryMovementValidation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InventoryMovementValidationTests {

    //reservation
    @Test
    void reservation_invalidPhysicalAmount(){
        CreateMovementDto dto = dto(3001, 1001, 3,
                1, LocalDateTime.now(),MovementReason.RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void reservation_invalidReservationAmount(int amount){
        CreateMovementDto dto = dto(3001, 1001, 0,
                amount, LocalDateTime.now(),MovementReason.RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void reservation_nullOrder(){
        CreateMovementDto dto = dto(null, 1001, 0,
                2, LocalDateTime.now(),MovementReason.RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    //cancel reservation
    @Test
    void cancelReservation_invalidPhysicalAmount(){
        CreateMovementDto dto = dto(3001, 1001, 2,
                -1, LocalDateTime.now(),MovementReason.CANCEL_RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    void cancelReservation_invalidReservationAmount(int amount){
        CreateMovementDto dto = dto(3001, 1001, 0,
                amount, LocalDateTime.now(),MovementReason.CANCEL_RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void cancelReservation_nullOrder(){
        CreateMovementDto dto = dto(null, 1001, 0,
                -2, LocalDateTime.now(),MovementReason.CANCEL_RESERVATION);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }
    //initial_stock
    @Test
    void initialStock_invalidReservationAmount(){
        CreateMovementDto dto = dto(null, 1001, 2,
                3, LocalDateTime.now(),MovementReason.INITIAL_STOCK);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void initialStock_invalidPhysicalAmount(int amount){
        CreateMovementDto dto = dto(null, 1001, amount,
                0, LocalDateTime.now(),MovementReason.INITIAL_STOCK);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void initialStock_notNullOrder(){
        CreateMovementDto dto = dto(3001, 1001, 2,
                0, LocalDateTime.now(),MovementReason.INITIAL_STOCK);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    //change quantity
    @Test
    void changeTotalQuantity_invalidPhysicalAmount(){
        CreateMovementDto dto = dto(null, 1001, 0,
                0, LocalDateTime.now(),MovementReason.CHANGE_TOTAL_QUANTITY);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void changeTotalQuantity_invalidReservationAmount(){
        CreateMovementDto dto = dto(null, 1001, 2,
                2, LocalDateTime.now(),MovementReason.CHANGE_TOTAL_QUANTITY);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void changeTotalQuantity_notNullOrder(){
        CreateMovementDto dto = dto(3001, 1001, 2,
                0, LocalDateTime.now(),MovementReason.CHANGE_TOTAL_QUANTITY);

        assertThrows(InvalidMovementException.class ,
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    //valid tests
    @Test
    void reservation_valid(){
        CreateMovementDto dto = dto(3001, 1001, 0,
                2,LocalDateTime.now() , MovementReason.RESERVATION);
        assertDoesNotThrow(
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void cancelReservation_valid(){
        CreateMovementDto dto = dto(3001, 1001, 0,
                -2,LocalDateTime.now() , MovementReason.CANCEL_RESERVATION);
        assertDoesNotThrow(
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void initialStock_valid(){
        CreateMovementDto dto = dto(null, 1001, 2,
                0,LocalDateTime.now() , MovementReason.INITIAL_STOCK);
        assertDoesNotThrow(
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void changeTotalQuantity_validNegative(){
        CreateMovementDto dto = dto(null, 1001, -2,
                0,LocalDateTime.now() , MovementReason.CHANGE_TOTAL_QUANTITY);
        assertDoesNotThrow(
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void changeTotalQuantity_validPositive(){
        CreateMovementDto dto = dto(null, 1001, 2,
                0,LocalDateTime.now() , MovementReason.CHANGE_TOTAL_QUANTITY);
        assertDoesNotThrow(
                ()-> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    //null tests
    @Test
    void nullCreateMovementDto(){
        assertThrows(IllegalOrNullArgumentException.class,
                () -> InventoryMovementValidation.createInventoryMovementValidation(null));
    }

    @Test
    void nullMovementReason(){
        CreateMovementDto dto = dto(3001, 1001, 0,
                2, LocalDateTime.now(),null);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void nullMovementCreatedAt(){
        CreateMovementDto dto = dto(3001, 1001, 0,
                2, null,MovementReason.RESERVATION);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void nullMovementPhysicalChange(){
        CreateMovementDto dto = dto(3001, 1001, null,
                2, LocalDateTime.now(),MovementReason.RESERVATION);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }

    @Test
    void nullMovementReservationChange(){
        CreateMovementDto dto = dto(3001, 1001, 0,
                null, LocalDateTime.now(),MovementReason.RESERVATION);

        assertThrows(IllegalOrNullArgumentException.class,
                () -> InventoryMovementValidation.createInventoryMovementValidation(dto));
    }


    //------------------------
    private static CreateMovementDto dto(Integer orderId, Integer productId, Integer physicalChange,
                                        Integer reservedChange, LocalDateTime createdAt,
                                        MovementReason reason)
    {
        CreateMovementDto dto = new CreateMovementDto();
        dto.setOrderId(orderId);
        dto.setProductId(productId);
        dto.setPhysicalChange(physicalChange);
        dto.setReservedChange(reservedChange);
        dto.setCreatedAt(createdAt);
        dto.setReason(reason);
        return dto;
    }
}
