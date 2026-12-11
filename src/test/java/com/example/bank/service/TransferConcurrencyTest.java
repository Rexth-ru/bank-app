package com.example.bank.service;

import com.example.bank.exception.ApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest
public class TransferConcurrencyTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("banktest")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TransferService transferService;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM phone_data");
        jdbc.update("DELETE FROM email_data");
        jdbc.update("DELETE FROM accounts");
        jdbc.update("DELETE FROM users");

        jdbc.update(
                "INSERT INTO users(id, name, date_of_birth, password_hash) " +
                        "VALUES (1, 'Anna', '1993-05-01', 'test'), " +
                        "(2, 'Boris', '1990-05-01', 'test')"
        );

        jdbc.update(
                "INSERT INTO accounts(user_id, balance, initial_balance) " +
                        "VALUES (1, 1000.00, 1000.00), " +
                        "(2, 0.00, 0.00)"
        );
    }

    @Test
    public void shouldPreventConcurrentDoubleSpending() throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<Boolean> first = executor.submit(() -> {
                ready.countDown();
                start.await();

                return transfer(1L, 2L);
            });

            Future<Boolean> second = executor.submit(() -> {
                ready.countDown();
                start.await();

                return transfer(1L, 2L);
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS));

            start.countDown();

            boolean firstSuccess = first.get(10, TimeUnit.SECONDS);
            boolean secondSuccess = second.get(10, TimeUnit.SECONDS);

            assertNotEquals(firstSuccess, secondSuccess);

            BigDecimal annaBalance = jdbc.queryForObject(
                    "SELECT balance FROM accounts WHERE user_id = 1",
                    BigDecimal.class
            );

            BigDecimal borisBalance = jdbc.queryForObject(
                    "SELECT balance FROM accounts WHERE user_id = 2",
                    BigDecimal.class
            );

            assertEquals(0, annaBalance.compareTo(new BigDecimal("200.00")));
            assertEquals(0, borisBalance.compareTo(new BigDecimal("800.00")));

        } finally {
            executor.shutdownNow();
        }
    }

    private boolean transfer(Long from, Long to) {
        try {
            transferService.transfer(
                    from,
                    to,
                    new BigDecimal("800.00")
            );

            return true;

        } catch (ApiException e) {
            return false;
        }
    }
}
