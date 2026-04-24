package com.quiz;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class QuizLeaderboard {
    // TODO: Replace with your actual registration number
    private static final String REG_NO = "2024CS101"; 
    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();

    public static void main(String[] args) {
        System.out.println("Starting Quiz Leaderboard processing for RegNo: " + REG_NO);
        
        // Use a Set to deduplicate events based on (roundId + participant)
        Set<String> processedEvents = new HashSet<>();
        
        // Map to store total score per participant
        Map<String, Integer> participantScores = new HashMap<>();

        try {
            // 1. Poll the validator API 10 times
            for (int pollIndex = 0; pollIndex < 10; pollIndex++) {
                System.out.println("Fetching poll " + pollIndex + "...");
                String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + pollIndex;
                
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .GET()
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 200) {
                    JsonNode root = mapper.readTree(response.body());
                    JsonNode events = root.path("events");
                    
                    if (events.isArray()) {
                        for (JsonNode event : events) {
                            String roundId = event.path("roundId").asText();
                            String participant = event.path("participant").asText();
                            int score = event.path("score").asInt();
                            
                            // 3. Deduplicate API response data using (roundId + participant)
                            String uniqueKey = roundId + "_" + participant;
                            
                            if (!processedEvents.contains(uniqueKey)) {
                                processedEvents.add(uniqueKey);
                                // 4. Aggregate scores per participant
                                participantScores.put(participant, participantScores.getOrDefault(participant, 0) + score);
                            } else {
                                System.out.println("Duplicate event ignored: " + uniqueKey);
                            }
                        }
                    }
                } else {
                    System.err.println("Failed to fetch poll " + pollIndex + ". Status code: " + response.statusCode());
                    System.err.println("Response: " + response.body());
                }

                // Mandatory 5-second delay
                if (pollIndex < 9) {
                    System.out.println("Waiting 5 seconds before next poll...");
                    Thread.sleep(5000);
                }
            }

            // 5. Generate leaderboard sorted by totalScore (descending)
            List<Map.Entry<String, Integer>> leaderboardList = new ArrayList<>(participantScores.entrySet());
            leaderboardList.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            ArrayNode leaderboardArray = mapper.createArrayNode();
            
            // 6. Compute total score across all users
            int totalScoreAllUsers = 0;
            
            System.out.println("\n--- Final Leaderboard ---");
            for (Map.Entry<String, Integer> entry : leaderboardList) {
                String participant = entry.getKey();
                int score = entry.getValue();
                totalScoreAllUsers += score;
                
                System.out.println(participant + ": " + score);
                
                ObjectNode node = mapper.createObjectNode();
                node.put("participant", participant);
                node.put("totalScore", score);
                leaderboardArray.add(node);
            }
            System.out.println("Total score across all users: " + totalScoreAllUsers);

            // 7. Submit leaderboard once
            System.out.println("\nSubmitting result...");
            ObjectNode payload = mapper.createObjectNode();
            payload.put("regNo", REG_NO);
            payload.set("leaderboard", leaderboardArray);
            
            String jsonPayload = mapper.writeValueAsString(payload);
            
            HttpRequest submitRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/quiz/submit"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();
                    
            HttpResponse<String> submitResponse = client.send(submitRequest, HttpResponse.BodyHandlers.ofString());
            
            System.out.println("Submit Response Code: " + submitResponse.statusCode());
            System.out.println("Submit Response Body: " + submitResponse.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
