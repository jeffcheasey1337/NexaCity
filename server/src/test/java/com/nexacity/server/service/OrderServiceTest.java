package com.nexacity.server.service;

import com.nexacity.server.dto.request.*;
import com.nexacity.server.entity.*;
import com.nexacity.server.event.OrderStatusChangedEvent;
import com.nexacity.server.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService")
class OrderServiceTest {

    @Mock OrderRepository       orderRepo;
    @Mock UserRepository        userRepo;
    @Mock ProductRepository     productRepo;
    @Mock ApplicationEventPublisher eventPublisher;

    @InjectMocks OrderService orderService;

    private User buyer;
    private Product product;

    @BeforeEach
    void setUp() {
        buyer = User.builder().id(10L).name("Покупатель")
            .email("buyer@test.ru").role(User.Role.USER)
            .nexaCoins(100).build();

        product = Product.builder().id(1L).title("iPhone 15")
            .price(89990.0).stockCount(5).isActive(true).build();
    }

    // ── create ───────────────────────────────────────────

    @Test
    @DisplayName("createOrder — успешно создаёт заказ с позициями")
    void createOrder_success_savesOrder() {
        when(userRepo.findById(10L)).thenReturn(Optional.of(buyer));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(productRepo.decrementStock(1L, 2)).thenReturn(1);

        var savedOrder = Order.builder()
            .id(42L).user(buyer).orderNumber("NC-00042")
            .status(Order.OrderStatus.PENDING)
            .type(Order.OrderType.MARKET)
            .totalAmount(179980.0).isPaid(false)
            .items(List.of())
            .build();
        when(orderRepo.save(any())).thenReturn(savedOrder);

        var req = buildOrderRequest(1L, 2);
        var result = orderService.create(req, 10L);

        assertThat(result.success).isTrue();
        assertThat(result.data.orderNumber).isEqualTo("NC-00042");
        assertThat(result.data.status).isEqualTo("PENDING");
        verify(orderRepo).save(any(Order.class));
    }

    @Test
    @DisplayName("createOrder — нет в наличии бросает исключение")
    void createOrder_outOfStock_throws() {
        when(userRepo.findById(10L)).thenReturn(Optional.of(buyer));
        when(productRepo.findById(1L)).thenReturn(Optional.of(product));
        when(productRepo.decrementStock(1L, 10)).thenReturn(0); // 0 = не смогли списать

        var req = buildOrderRequest(1L, 10);

        assertThatThrownBy(() -> orderService.create(req, 10L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("наличии");
    }

    @Test
    @DisplayName("createOrder — несуществующий пользователь бросает исключение")
    void createOrder_unknownUser_throws() {
        when(userRepo.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.create(buildOrderRequest(1L, 1), 999L))
            .isInstanceOf(RuntimeException.class);
    }

    // ── updateStatus ─────────────────────────────────────

    @Test
    @DisplayName("updateStatus — публикует OrderStatusChangedEvent")
    void updateStatus_publishesEvent() {
        var order = Order.builder().id(42L).user(buyer)
            .status(Order.OrderStatus.CONFIRMED)
            .items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenReturn(order);

        orderService.updateStatus(42L, "DELIVERING", 10L);

        verify(eventPublisher).publishEvent(any(OrderStatusChangedEvent.class));
    }

    @Test
    @DisplayName("updateStatus DONE — начисляет NexaCoins (1% от суммы)")
    void updateStatus_done_grantsNexaCoins() {
        var order = Order.builder().id(42L).user(buyer)
            .status(Order.OrderStatus.DELIVERING)
            .totalAmount(10000.0)
            .items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenReturn(order);

        orderService.updateStatus(42L, "DONE", 10L);

        verify(userRepo).addCoins(10L, 100); // 1% от 10000 = 100
    }

    // ── cancel ───────────────────────────────────────────

    @Test
    @DisplayName("cancel — статус меняется на CANCELLED")
    void cancel_changesStatusToCancelled() {
        var order = Order.builder().id(42L).user(buyer)
            .status(Order.OrderStatus.PENDING).items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = orderService.cancel(42L, 10L);

        assertThat(result.data.status).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("cancel — нельзя отменить чужой заказ")
    void cancel_otherUsersOrder_throws() {
        var otherUser = User.builder().id(99L).build();
        var order = Order.builder().id(42L).user(otherUser)
            .items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(42L, 10L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("доступ");
    }

    // ── pay ──────────────────────────────────────────────

    @Test
    @DisplayName("pay NEXACOINS — списывает монеты с баланса")
    void pay_withNexaCoins_deductsCoins() {
        var order = Order.builder().id(42L).user(buyer)
            .status(Order.OrderStatus.PENDING)
            .totalAmount(500.0).isPaid(false).items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenReturn(order);

        var req = new PaymentRequest();
        req.setMethod("NEXACOINS");

        var result = orderService.pay(42L, req, 10L);

        assertThat(result.data.success).isTrue();
        verify(userRepo).addCoins(10L, -500); // списание
    }

    @Test
    @DisplayName("pay CARD — заказ помечается оплаченным")
    void pay_withCard_marksAsPaid() {
        var order = Order.builder().id(42L).user(buyer)
            .status(Order.OrderStatus.PENDING)
            .totalAmount(1000.0).isPaid(false).items(List.of()).build();
        when(orderRepo.findById(42L)).thenReturn(Optional.of(order));
        when(orderRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var req = new PaymentRequest(); req.setMethod("CARD");
        var result = orderService.pay(42L, req, 10L);

        assertThat(result.data.success).isTrue();
        assertThat(result.data.amount).isEqualTo(1000.0);
    }

    // ── helpers ──────────────────────────────────────────

    private CreateOrderRequest buildOrderRequest(long productId, int qty) {
        var item = new OrderItemRequest();
        item.setProductId(productId); item.setQuantity(qty);
        var req = new CreateOrderRequest();
        req.setType("MARKET"); req.setPaymentMethod("CARD");
        req.setItems(List.of(item));
        return req;
    }
}
