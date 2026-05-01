package com.nexacity.server.repository;

import com.nexacity.server.entity.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

// ════════════════════════════════════════════════════════
// UserRepositoryTest — @DataJpaTest (H2 in-memory)
// ════════════════════════════════════════════════════════
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository")
class UserRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired UserRepository    repo;

    private User savedUser;

    @BeforeEach
    void setUp() {
        savedUser = em.persistAndFlush(User.builder()
            .name("Алексей Иванов")
            .email("alex@test.ru")
            .phone("+79991234567")
            .passwordHash("$2a$hash")
            .role(User.Role.USER)
            .isVerified(true).isBanned(false)
            .nexaCoins(50).level(2).xpPoints(300)
            .build());
    }

    @Test
    @DisplayName("findByEmail — находит существующего пользователя")
    void findByEmail_existingUser_found() {
        var result = repo.findByEmail("alex@test.ru");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Алексей Иванов");
        assertThat(result.get().getRole()).isEqualTo(User.Role.USER);
    }

    @Test
    @DisplayName("findByEmail — несуществующий email возвращает empty")
    void findByEmail_unknownEmail_empty() {
        assertThat(repo.findByEmail("nobody@test.ru")).isEmpty();
    }

    @Test
    @DisplayName("existsByEmail — true для занятого email")
    void existsByEmail_taken_returnsTrue() {
        assertThat(repo.existsByEmail("alex@test.ru")).isTrue();
    }

    @Test
    @DisplayName("existsByEmail — false для свободного email")
    void existsByEmail_free_returnsFalse() {
        assertThat(repo.existsByEmail("free@test.ru")).isFalse();
    }

    @Test
    @DisplayName("findByRole — возвращает только пользователей с нужной ролью")
    void findByRole_userRole_returnsOnlyUsers() {
        em.persistAndFlush(User.builder().name("Продавец").email("seller@test.ru")
            .passwordHash("h").role(User.Role.SELLER).build());

        List<User> users = repo.findByRole(User.Role.USER);

        assertThat(users).hasSize(1);
        assertThat(users.get(0).getRole()).isEqualTo(User.Role.USER);
    }

    @Test
    @DisplayName("addCoins — увеличивает баланс")
    void addCoins_increaseBalance() {
        repo.addCoins(savedUser.getId(), 100);
        em.clear();

        var updated = repo.findById(savedUser.getId()).orElseThrow();
        assertThat(updated.getNexaCoins()).isEqualTo(150); // 50 + 100
    }

    @Test
    @DisplayName("setBanned — блокирует пользователя")
    void setBanned_true_banUser() {
        repo.setBanned(savedUser.getId(), true);
        em.clear();

        var updated = repo.findById(savedUser.getId()).orElseThrow();
        assertThat(updated.isBanned()).isTrue();
    }

    @Test
    @DisplayName("countNewUsers — считает только новых за период")
    void countNewUsers_countsOnly_newUsersInPeriod() {
        // savedUser был создан только что — попадает в период
        long count = repo.countNewUsers(LocalDateTime.now().minusHours(1));
        assertThat(count).isGreaterThanOrEqualTo(1);
    }

    @Test
    @DisplayName("findByFirebaseUid — находит по UID")
    void findByFirebaseUid_exists_found() {
        em.persistAndFlush(User.builder().name("FB User").email("fb@test.ru")
            .firebaseUid("firebase-uid-123").passwordHash("h").build());

        var result = repo.findByFirebaseUid("firebase-uid-123");
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("fb@test.ru");
    }
}

// ════════════════════════════════════════════════════════
// OrderRepositoryTest
// ════════════════════════════════════════════════════════
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("OrderRepository")
class OrderRepositoryTest {

    @Autowired TestEntityManager em;
    @Autowired OrderRepository   repo;

    private User user;

    @BeforeEach
    void setUp() {
        user = em.persistAndFlush(User.builder()
            .name("Покупатель").email("buyer@test.ru")
            .passwordHash("h").role(User.Role.USER).build());
    }

    private Order saveOrder(Order.OrderStatus status, double total) {
        return em.persistAndFlush(Order.builder()
            .user(user).orderNumber("NC-" + System.nanoTime())
            .type(Order.OrderType.MARKET).status(status)
            .totalAmount(total).isPaid(status == Order.OrderStatus.DONE)
            .items(java.util.List.of())
            .build());
    }

    @Test
    @DisplayName("findByUserIdOrderByCreatedAtDesc — возвращает заказы пользователя")
    void findByUserId_returnsUserOrders() {
        saveOrder(Order.OrderStatus.DONE, 1000.0);
        saveOrder(Order.OrderStatus.PENDING, 500.0);

        var orders = repo.findByUserIdOrderByCreatedAtDesc(user.getId());

        assertThat(orders).hasSize(2);
    }

    @Test
    @DisplayName("findByUserIdAndStatusNotIn — исключает DONE и CANCELLED")
    void findActiveOrders_excludesDoneAndCancelled() {
        saveOrder(Order.OrderStatus.PENDING,   500.0);
        saveOrder(Order.OrderStatus.DONE,     1000.0);
        saveOrder(Order.OrderStatus.CANCELLED, 200.0);

        var active = repo.findByUserIdAndStatusNotIn(user.getId(),
            List.of(Order.OrderStatus.DONE, Order.OrderStatus.CANCELLED));

        assertThat(active).hasSize(1);
        assertThat(active.get(0).getStatus()).isEqualTo(Order.OrderStatus.PENDING);
    }

    @Test
    @DisplayName("countByStatus — считает только PENDING")
    void countByStatus_onlyPending() {
        saveOrder(Order.OrderStatus.PENDING, 100.0);
        saveOrder(Order.OrderStatus.PENDING, 200.0);
        saveOrder(Order.OrderStatus.DONE,    300.0);

        long count = repo.countByStatus(Order.OrderStatus.PENDING);
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("sumRevenueSince — суммирует только оплаченные")
    void sumRevenueSince_onlyPaidOrders() {
        saveOrder(Order.OrderStatus.DONE,    1000.0); // isPaid = true
        saveOrder(Order.OrderStatus.PENDING,  500.0); // isPaid = false

        Double sum = repo.sumRevenueSince(LocalDateTime.now().minusHours(1));
        assertThat(sum).isEqualTo(1000.0);
    }

    @Test
    @DisplayName("sumRevenueSince — возвращает null если нет оплаченных")
    void sumRevenueSince_noOrders_returnsNull() {
        saveOrder(Order.OrderStatus.PENDING, 500.0);

        Double sum = repo.sumRevenueSince(LocalDateTime.now().minusHours(1));
        assertThat(sum).isNull();
    }
}
