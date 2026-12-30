package com.example.order_flow.advices;

import com.example.order_flow.exceptions.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class ControllerAdviceExceptions {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex)
    {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            ConstraintViolationException ex)
    {
        Map<String, String> errors = new HashMap<>();
        ex.getConstraintViolations().forEach(
                e -> errors.put(e.getPropertyPath().toString(),
                        e.getMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    //-----------------
    @ExceptionHandler(ProductNotAvailableException.class)
    public ResponseEntity<String> handleProductNotAvailableException(){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("This Product is Not Available Now!");
    }

    @ExceptionHandler(OrderNotOpenException.class)
    public ResponseEntity<String> handleOrderNotOpenException(
            OrderNotOpenException ex)
    {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(ProductHasNoInventoryException.class)
    public ResponseEntity<String> handleProductHasNoInventoryException(){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("There is no inventory for this product.");
    }

    @ExceptionHandler(DuplicateMovementException.class)
    public ResponseEntity<String> handleDuplicateMovementException(
            DuplicateMovementException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InvalidMovementException.class)
    public ResponseEntity<String> handleIllegalReservationReasonException(
            InvalidMovementException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(IllegalOrNullArgumentException.class)
    public ResponseEntity<String> handleIllegalOrNullArgumentException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Invalid parameter!");
    }

    @ExceptionHandler(ProductExistsException.class)
    public ResponseEntity<String> handleProductExistsException(ProductExistsException e){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(e.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> handleProductNotFoundException(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product not found!");
    }

    @ExceptionHandler(InventoryProductExistException.class)
    public ResponseEntity<String> handleInventoryProductExistException(){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Inventory for this product already exist!");
    }

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<String> handleInventoryNotFoundException(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Inventory with this id not found!");
    }

    @ExceptionHandler(InvalidQuantityChangeException.class)
    public ResponseEntity<String> handleInvalidQuantityChangeException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Invalid amount to change quantity!");
    }

    @ExceptionHandler(InvalidReservationAmountException.class)
    public ResponseEntity<String> handleInvalidReservationAmountException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Out of bound reservation amount!");
    }

    @ExceptionHandler(InventoryNotFoundForProductException.class)
    public ResponseEntity<String> handleInventoryNotFoundForProductException(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Inventory not found for this product!");
    }

    @ExceptionHandler(MovementNotExistsForProductException.class)
    public ResponseEntity<String> handleMovementNotExistsForProductException(){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Inventory Movement not found for this product!");
    }

    //
    @ExceptionHandler(InactiveProductException.class)
    public ResponseEntity<String> handleInactiveProductException(
            InactiveProductException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<String> handleOrderNotFoundException(
            OrderNotFoundException ex)
    {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(NullOrderItemListException.class)
    public ResponseEntity<String> handleNullOrderItemListException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Order Items is null !!");
    }

    @ExceptionHandler(InvalidOrderItemException.class)
    public ResponseEntity<String> handleInvalidOrderItemException(){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Order Item is invalid !!");
    }

    @ExceptionHandler(DuplicateProductInOrderException.class)
    public ResponseEntity<String> handleDuplicateProductInOrderException(
            DuplicateProductInOrderException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ex.getMessage());
    }

    @ExceptionHandler(OrderCancelFailException.class)
    public ResponseEntity<String> handleOrderCancelFailException(
            OrderCancelFailException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(OrderExpirationFailException.class)
    public ResponseEntity<String> handleOrderExpirationFailException(
            OrderExpirationFailException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(PayOrderFailException.class)
    public ResponseEntity<String> handlePayOrderFailException(
            PayOrderFailException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<String> handlePaymentNotFoundException(
            PaymentNotFoundException ex)
    {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ex.getMessage());
    }

    @ExceptionHandler(InventoryFailException.class)
    public ResponseEntity<String> handleInventoryFailException(
            InventoryFailException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(UpdateProductFailException.class)
    public ResponseEntity<String> handleUpdateProductFailException(
            UpdateProductFailException ex)
    {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(RefundException.class)
    public ResponseEntity<String> handleRefundException(RefundException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }

    @ExceptionHandler(PayGatewayExceptions.class)
    public ResponseEntity<String> handlePayGatewayExceptions(PayGatewayExceptions ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ex.getMessage());
    }
}
