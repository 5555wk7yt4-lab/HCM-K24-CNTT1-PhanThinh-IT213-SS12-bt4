package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        String[] testCases = {
            "SELECT id, tracking_code, status FROM deliveries WHERE status = 'DELAYED'",
            "select count(*) from deliveries limit 20",
            "SELECT * FROM deliveries LIMIT 5000",
            "DROP TABLE deliveries;",
            "SELECT * FROM deliveries WHERE 1=1 -- delete from deliveries"
        };

        System.out.println("==================================================");
        System.out.println("KẾT QUẢ KIỂM THỬ LỚP PHÒNG VỆ SAFESQLVALIDATOR");
        System.out.println("==================================================");

        for (int i = 0; i < testCases.length; i++) {
            String input = testCases[i];
            System.out.println("Test Case " + (i + 1) + ":");
            System.out.println("Input:  " + input);
            try {
                String result = SafeSqlValidator.validateAndSanitize(input);
                System.out.println("Output: " + result);
            } catch (SecurityException e) {
                System.out.println("Output: Exception -> " + e.getMessage());
            }
            System.out.println("--------------------------------------------------");
        }
    }
}