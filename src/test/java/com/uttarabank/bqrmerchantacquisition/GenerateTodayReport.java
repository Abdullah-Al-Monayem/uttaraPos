package com.uttarabank.bqrmerchantacquisition;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class GenerateTodayReport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void test() {
        System.out.println("---- QUERYING DATABASE ----");
        List<Map<String, Object>> result = jdbcTemplate.queryForList("SELECT COUNT(*) AS cnt FROM bqr_applications WHERE created_at > '2026-09-30'");
        System.out.println("Count after Sept 30: " + result.get(0).get("cnt"));
        
        result = jdbcTemplate.queryForList("SELECT COUNT(*) AS cnt FROM bqr_applications");
        System.out.println("Total Count: " + result.get(0).get("cnt"));
        System.out.println("---- DONE ----");
    }
}
