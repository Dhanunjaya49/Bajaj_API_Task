package com.example.demo.bajaj.Service;


import com.example.demo.bajaj.dto.GenerateWebhookRequest;
import com.example.demo.bajaj.dto.GenerateWebhookResponse;
import com.example.demo.bajaj.entity.sqlSolution;
import com.example.demo.bajaj.repository.SqlSolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TestFlowService {

    private final SqlSolutionRepository sqlSolutionRepository;

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://bfhldevapigw.healthrx.co.in")
            .build();

    // TODO: change to YOUR real details
    private static final String NAME  = "John Doe";
    private static final String REGNO = "REG12347"; // replace with your regNo
    private static final String EMAIL = "john@example.com";

    public void runFlow() {
        // 1. Call generateWebhook
        GenerateWebhookRequest reqBody =
                new GenerateWebhookRequest(NAME, REGNO, EMAIL);

        GenerateWebhookResponse response = webClient.post()
                .uri("/hiring/generateWebhook/JAVA")
                .body(Mono.just(reqBody), GenerateWebhookRequest.class)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block(); // blocking is fine in startup flow

        if (response == null) {
            throw new RuntimeException("generateWebhook response is null");
        }

        String webhookUrl  = response.getWebhook();
        String accessToken = response.getAccessToken();

        // 2. Decide question based on last two digits of regNo
        int lastTwo = extractLastTwoDigits(REGNO);
        boolean isOddQuestion = (lastTwo % 2 != 0);

        String finalSqlQuery = solveSqlQuestion(isOddQuestion);
        // NOTE: you must implement solveSqlQuestion() by reading Google Drive question
        // and writing correct SQL manually.

        // 3. Store in DB
        sqlSolution solution = new sqlSolution();
        solution.setRegNo(REGNO);
        solution.setQuestionType(isOddQuestion ? "ODD" : "EVEN");
        solution.setFinalQuery(finalSqlQuery);
        sqlSolutionRepository.save(solution);

        // 4. POST finalQuery to webhook using JWT token
        sendFinalQueryToWebhook(webhookUrl, accessToken, finalSqlQuery);
    }

    private int extractLastTwoDigits(String regNo) {
        // Take last two numeric characters from regNo
        String digits = regNo.replaceAll("\\D", "");
        if (digits.length() < 2) {
            throw new IllegalArgumentException("regNo does not contain enough digits: " + regNo);
        }
        String lastTwo = digits.substring(digits.length() - 2);
        return Integer.parseInt(lastTwo);
    }

    private String solveSqlQuestion(boolean oddQuestion) {
        // TODO:
        //  If oddQuestion == true, open Question 1 Google Drive link in browser,
        //  read the SQL problem and manually write the correct SQL query here.
        //  If false, do the same for Question 2.
        //
        //  Example placeholder:
        if (oddQuestion) {
            // return "SELECT ... FROM ... WHERE ..."; // Replace with real answer
            return "SELECT 1"; // temporary
        } else {
            // return "SELECT ..."; // real answer for Question 2
            return "SELECT 2"; // temporary
        }
    }

    private void sendFinalQueryToWebhook(String webhookUrl,
                                         String accessToken,
                                         String finalSqlQuery) {

        webClient.post()
                .uri(webhookUrl)   // this webhook already includes /hiring/testWebhook/JAVA internally
                .headers(headers -> headers.set("Authorization", accessToken))
                .bodyValue(new FinalQueryBody(finalSqlQuery))
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    // Inner static class for request body { "finalQuery": "..." }
    record FinalQueryBody(String finalQuery) {}
}
