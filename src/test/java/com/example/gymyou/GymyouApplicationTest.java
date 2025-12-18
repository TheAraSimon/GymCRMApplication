package com.example.gymyou;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class GymyouApplicationTest {

    @Test
    void contextLoads() {
    }

    @Test
    void mainMethodRunsWithoutErrors() {
        assertDoesNotThrow(() -> GymyouApplication.main(new String[]{}));
    }
}

