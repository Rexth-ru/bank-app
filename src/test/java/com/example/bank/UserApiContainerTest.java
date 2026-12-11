package com.example.bank;

import com.example.bank.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
class UserApiContainerTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("banktest").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void db(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.redis.host", () -> "localhost");
        r.add("spring.cache.type", () -> "none");
    }

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    MockMvc mvc;

    @Autowired
    JwtService jwt;

    @BeforeEach
    void data() {
        jdbc.update("delete from phone_data");
        jdbc.update("delete from email_data");
        jdbc.update("delete from accounts");
        jdbc.update("delete from users");
        jdbc.update("insert into users(id,name,date_of_birth,password_hash) values (1,'Anna','1993-05-01','$2a$10$7EqJtq98hPqEX7fNZaFWoO5u5s8h5Q5z5V7y9jz5h6W5Z5Z5Z5Z5K')");
        jdbc.update("insert into accounts(user_id,balance,initial_balance) values (1,100.00,100.00)");
        jdbc.update("insert into email_data(user_id,email) values (1,'anna@example.com')");
        jdbc.update("insert into phone_data(user_id,phone) values (1,'79207865432')");
    }

    @Test
    void searchUsersRequiresJwtAndReturnsUser() throws Exception {
        String token = jwt.generate(1L);
        mvc.perform(get("/api/users").header("Authorization", "Bearer " + token).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].name").value("Anna"));
    }
}
