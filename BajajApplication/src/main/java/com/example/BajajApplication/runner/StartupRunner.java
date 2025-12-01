package com.example.BajajApplication.runner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.example.BajajApplication.model.WebhookResponse;
import com.example.BajajApplication.service.WebhookService;

@Component
public class StartupRunner implements ApplicationRunner {

    @Autowired
    private WebhookService service;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {

            WebhookResponse response = service.generateWebhook();

            System.out.println("Webhook " + response.getWebhook());
            System.out.println("Access Token" + response.getAccessToken());


            // Question 2 SQL Query
            String finalSql = """
                WITH ranked_employees AS (
                    SELECT 
                        e.EMP_ID,
                        e.FIRST_NAME,
                        e.LAST_NAME,
                        e.DOB,
                        e.DEPARTMENT,
                        ROW_NUMBER() OVER(PARTITION BY e.DEPARTMENT ORDER BY e.EMP_ID) AS rn
                    FROM EMPLOYEE e
                    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID
                    WHERE p.AMOUNT > 70000
                )
                SELECT 
                    d.DEPARTMENT_NAME,
                    AVG(FLOOR(DATEDIFF(CURDATE(), re.DOB)/365)) AS AVERAGE_AGE,
                    GROUP_CONCAT(CONCAT(re.FIRST_NAME, ' ', re.LAST_NAME) 
                                 ORDER BY re.EMP_ID SEPARATOR ', ') AS EMPLOYEE_LIST
                FROM DEPARTMENT d
                JOIN ranked_employees re ON d.DEPARTMENT_ID = re.DEPARTMENT
                WHERE re.rn <= 10
                GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME
                ORDER BY d.DEPARTMENT_ID DESC;
                """;


            service.sendFinalSql(finalSql, response.getWebhook(), response.getAccessToken());

            System.out.println("SUCCESS");

        } catch (Exception e) {
            System.err.println("ERROR in application startup: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

