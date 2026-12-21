package com.example.order_flow.movement.integration;

import com.example.order_flow.dto.movement.CreateMovementDto;
import com.example.order_flow.dto.movement.InventoryMovementResponseDto;
import com.example.order_flow.entity.InventoryMovement;
import com.example.order_flow.entity.Order;
import com.example.order_flow.entity.Product;
import com.example.order_flow.entity.enums.MovementReason;
import com.example.order_flow.entity.enums.OrderStatus;
import com.example.order_flow.entity.enums.ProductStatus;
import com.example.order_flow.exceptions.DuplicateMovementException;
import com.example.order_flow.repository.orderflow.InventoryMovementRepository;
import com.example.order_flow.repository.orderflow.OrderRepository;
import com.example.order_flow.repository.orderflow.ProductRepository;
import com.example.order_flow.service.InventoryMovementService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class MovementIntegrationTests {

    private static final LocalDateTime T = LocalDateTime.of(2026, 11, 1, 10, 0);

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InventoryMovementService movementService;
    @Autowired
    private InventoryMovementRepository movementRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrderRepository orderRepository;

    //--------------duplicate create movement tests---------------------

    @Test
    void createMovement_duplicateOrderProductReason_isRejected_andOnlyOneRowRemains(){
        Integer productId = createProduct();
        Integer orderId = createOrder();
        movementService.createInventoryMovement(
                dto(orderId, productId, 0, 2, T, MovementReason.RESERVATION));

        DuplicateMovementException e = assertThrows(DuplicateMovementException.class,
                () -> movementService.createInventoryMovement(
                        dto(orderId, productId, 0, 2, T.plusMinutes(1),
                                MovementReason.RESERVATION)));

        assertInstanceOf(DuplicateKeyException.class, e.getCause());
        assertEquals(1, movementsOf(productId).size());
    }

    @Test
    void createMovement_sameOrderAndProduct_differentReason_bothAccepted(){
        Integer productId = createProduct();
        Integer orderId = createOrder();

        movementService.createInventoryMovement(
                dto(orderId, productId, 0, 2, T, MovementReason.RESERVATION));
        movementService.createInventoryMovement(
                dto(orderId, productId, 0, -2, T.plusMinutes(5),
                        MovementReason.CANCEL_RESERVATION));

        assertEquals(2, movementsOf(productId).size());
    }

    @Test
    void createMovement_nullOrder_sameProductAndReason_bothAccepted(){
        Integer productId = createProduct();

        movementService.createInventoryMovement(
                dto(null, productId, 2, 0, T,
                        MovementReason.CHANGE_TOTAL_QUANTITY));
        movementService.createInventoryMovement(
                dto(null, productId, 5, 0, T.plusMinutes(5),
                        MovementReason.CHANGE_TOTAL_QUANTITY));

        assertEquals(2, movementsOf(productId).size());
    }


    //-------------get movement list by product id-------------------
    @Test
    void getMovementListByProductId_returnsNewestFirst(){
        Integer productId = createProduct();
        saveMovement(null, productId, 1, 0,
                T.plusMinutes(1), MovementReason.CHANGE_TOTAL_QUANTITY);
        saveMovement(null, productId, 2, 0,
                T, MovementReason.CHANGE_TOTAL_QUANTITY);
        saveMovement(null, productId, 3, 0,
                T.plusMinutes(2), MovementReason.CHANGE_TOTAL_QUANTITY);

        PagedModel<InventoryMovementResponseDto> result =
                movementService.getMovementListByProductId(productId,
                        PageRequest.of(0, 10));

        List<Integer> physicalChanges = result.getContent().stream()
                .map(InventoryMovementResponseDto::getPhysicalChange).toList();

        assertEquals(List.of(3, 1, 2), physicalChanges);
    }

    @Test
    void getMovementListByProductId_sameCreatedAt_biggerIdFirst(){
        Integer productId = createProduct();
        InventoryMovement first = saveMovement(null, productId, 1, 0,
                T, MovementReason.CHANGE_TOTAL_QUANTITY);
        InventoryMovement second = saveMovement(null, productId, 2, 0,
                T, MovementReason.CHANGE_TOTAL_QUANTITY);

        PagedModel<InventoryMovementResponseDto> result =
                movementService.getMovementListByProductId(productId,
                        PageRequest.of(0, 10));

        assertEquals(second.getInventoryMovementId(),
                result.getContent().get(0).getInventoryMovementId());
        assertEquals(first.getInventoryMovementId(),
                result.getContent().get(1).getInventoryMovementId());
    }

    //--------------------pagination mechanism--------------
    @Test
    void getMovementListByProductId_pagesCoverEveryRowExactlyOnce(){
        Integer productId = createProduct();
        Set<Integer> movementIds = new HashSet<>();
        for (int i = 0; i < 5; i++){
            movementIds.add(saveMovement(null, productId, i+1, 0,
                    T.plusMinutes(1),MovementReason.CHANGE_TOTAL_QUANTITY).getInventoryMovementId());
        }

        PagedModel<InventoryMovementResponseDto> p0 = movementService
                .getMovementListByProductId(productId, PageRequest.of(0, 2));
        PagedModel<InventoryMovementResponseDto> p1 = movementService
                .getMovementListByProductId(productId, PageRequest.of(1, 2));
        PagedModel<InventoryMovementResponseDto> p2 = movementService
                .getMovementListByProductId(productId, PageRequest.of(2, 2));
        PagedModel<InventoryMovementResponseDto> p3 = movementService
                .getMovementListByProductId(productId, PageRequest.of(3, 2));

        //5 movements - 4 pages - each page 2 movement - each page size is 2
        assertEquals(2, p0.getContent().size());
        assertEquals(2, p1.getContent().size());
        assertEquals(1, p2.getContent().size());
        assertEquals(5, p0.getMetadata().totalElements());
        assertEquals(3, p0.getMetadata().totalPages());

        List<Integer> seen = Stream.of(p0, p1, p2)
                .flatMap(p -> p.getContent().stream())
                .map(InventoryMovementResponseDto::getInventoryMovementId).toList();
        assertEquals(5, seen.size());
        assertEquals(movementIds, new HashSet<>(seen));

        assertTrue(p3.getContent().isEmpty());
        assertEquals(5, p3.getMetadata().totalElements());
    }

    //-------------------product filter----------------------
    @Test
    void getMovementListByProductId_returnsOnlyThatProductsMovements(){
        Integer productA = createProduct();
        Integer productB = createProduct();
        for (int i = 0; i < 3; i++)
            saveMovement(null, productA, i + 1, 0,
                    T.plusMinutes(i), MovementReason.CHANGE_TOTAL_QUANTITY);
        for (int i = 0; i < 2; i++)
            saveMovement(null, productB, i + 1, 0,
                    T.plusMinutes(i), MovementReason.CHANGE_TOTAL_QUANTITY);


        PagedModel<InventoryMovementResponseDto> result =
                movementService.getMovementListByProductId(productA,
                        PageRequest.of(0, 10));

        assertEquals(3, result.getContent().size());
        assertEquals(3, result.getMetadata().totalElements());
        assertTrue(result.getContent().stream()
                .allMatch(m ->
                        Objects.equals(m.getProductId(), productA)));
    }

    //---------------http-------------------
    @Test
    void getMovementsByProductId_overHttp_returnsFirstPage() throws Exception{
        Integer productId = createProduct();
        for (int i = 0; i < 3; i++){
            saveMovement(null, productId, i + 1, 0,
                    T.plusMinutes(i), MovementReason.CHANGE_TOTAL_QUANTITY);
        }

        mockMvc.perform(get("/movement/{productId}", productId)
                .param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].physicalChange")
                        .value(3))
                .andExpect(jsonPath("$.page.size").value(2))
                .andExpect(jsonPath("$.page.totalElements").value(3))
                .andExpect(jsonPath("$.page.totalPages").value(2));
    }

    @Test
    void getMovementsByProductId_overHttp_clampsOversizedPageSize() throws Exception{
        Integer productId = createProduct();

        mockMvc.perform(get("/movement/{productId}", productId)
                        .param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.size").value(100));
    }

    // ===================== I9: ترتیب سراسری (بدون وابستگی به داده‌ی دیتابیس) =====================

    @Test
    void getAllMovements_newestMovementComesFirst_andPageSizeIsRespected() {
        //create one movement with big date that should come first of all
        Integer productId = createProduct();
        InventoryMovement farFuture = saveMovement(null, productId, 1, 0,
                LocalDateTime.of(2099, 1, 1, 0, 0),
                MovementReason.CHANGE_TOTAL_QUANTITY);

        PagedModel<InventoryMovementResponseDto> result =
                movementService.getAllMovements(PageRequest.of(0, 10));

        assertEquals(farFuture.getInventoryMovementId(), result.getContent().get(0)
                .getInventoryMovementId());
        assertTrue(result.getContent().size() <= 10);
    }

    // ===================== I10: بر اساس سفارش =====================

    @Test
    void getMovementListByOrderId_returnsOnlyThatOrdersMovements_newestFirst() {
        Integer productId = createProduct();
        Integer orderA = createOrder();
        Integer orderB = createOrder();
        saveMovement(orderA, productId, 0, 2, T,
                MovementReason.RESERVATION);
        saveMovement(orderA, productId, 0, -2, T.plusMinutes(5),
                MovementReason.CANCEL_RESERVATION);
        saveMovement(orderB, productId, 0, 3, T, MovementReason.RESERVATION);

        List<InventoryMovementResponseDto> result = movementService.getMovementListByOrderId(orderA);

        assertEquals(2, result.size());
        assertEquals(MovementReason.CANCEL_RESERVATION, result.get(0).getReason());
        assertEquals(MovementReason.RESERVATION, result.get(1).getReason());
        assertTrue(result.stream()
                .allMatch(m -> Objects.equals(m.getOrderId(), orderA)));
    }

    // ===================== helpers =====================

    private Integer createProduct() {
        Product product = new Product();
        product.setName("Test-Movement-" + UUID.randomUUID().toString().substring(0, 8));
        product.setStatus(ProductStatus.ACTIVE);
        product.setCurrentPrice(BigDecimal.valueOf(100.41));
        return productRepository.save(product).getProductId();
    }

    private Integer createOrder() {
        Order order = new Order();
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setCreatedAt(LocalDateTime.of(2026, 10,
                9, 11, 0, 0));
        order.setExpireAt(LocalDateTime.of(2026, 12,
                29, 11, 0, 0));
        return orderRepository.save(order).getOrderId();
    }

    private InventoryMovement saveMovement(Integer orderId, Integer productId, int physical, int reserved,
                                           LocalDateTime createdAt, MovementReason reason) {
        InventoryMovement m = new InventoryMovement();
        m.setOrderId(orderId);
        m.setProductId(productId);
        m.setPhysicalChange(physical);
        m.setReservedChange(reserved);
        m.setCreatedAt(createdAt);
        m.setReason(reason);
        return movementRepository.save(m);
    }

    private static CreateMovementDto dto(Integer orderId, Integer productId, int physical, int reserved,
                                         LocalDateTime createdAt, MovementReason reason) {
        CreateMovementDto dto = new CreateMovementDto();
        dto.setOrderId(orderId);
        dto.setProductId(productId);
        dto.setPhysicalChange(physical);
        dto.setReservedChange(reserved);
        dto.setCreatedAt(createdAt);
        dto.setReason(reason);
        return dto;
    }

    private List<InventoryMovement> movementsOf(Integer productId) {
        return movementRepository.findByProductId(productId, PageRequest.of(0, 100))
                .getContent();
    }
}
