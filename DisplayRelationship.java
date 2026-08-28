package socialmedia;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DisplayRelationship extends Application {
    @Override
    public void start(Stage primaryStage) {

        user[] vertices = {
            new user("Jean", 190, 360),
            new user("Henry", 190, 180),
            new user("James", 400, 360),
            new user("Bob", 400, 180),
            new user("Louis", 610, 360),
            new user("John", 400, 520),
            new user("Alvin", 190, 520),
            new user("Kevin", 610, 180)
        };

        int[][] edges = {
            {0, 2}, {2, 0}, // Jean knows James
            {1, 3}, {3, 1}, // Henry knows Bob
            {2, 3}, {3, 2}, // James knows Bob
            {2, 4}, {4, 2}, // James knows Louis
            {2, 5}, {5, 2}, // James knows John
            {5, 6}, {6, 5}, // John knows Alvin
            {4, 7}, {7, 4}  // Louis knows Kevin
        };

        Graph<user> graph = new UnweightedGraph<>(vertices, edges);

        Map<String, String> likedPosts = new HashMap<>();
        likedPosts.put("Jean", "Food Post");
        likedPosts.put("Henry", "Food Post");
        likedPosts.put("Bob", "Sports Post");
        likedPosts.put("Louis", "Technology Post");
        likedPosts.put("Kevin", "Technology Post");

        // ---- BFS Recommendation (existing) ----
        System.out.println("======== BFS RECOMMENDATIONS ========");
        List<String> bfsRecommendations = SocialMediaBFS.recommendPosts(
                graph, likedPosts, "Jean", 2);
        System.out.println("\nFinal BFS recommendation for Jean:");
        for (String post : bfsRecommendations) {
            System.out.println("- Recommend " + post + " to Jean");
        }

        // ---- Metapath Recommendations (new) ----
        System.out.println("\n======== METAPATH RECOMMENDATIONS ========");
        MetapathRecommender metapath = new MetapathRecommender(graph, likedPosts);

        // 1. Post recommendation (U-K-U-L-P)
        Map<String, Integer> postScores = metapath.recommendPostsMetapath("Jean");
        System.out.println("\nMetapath Post Recommendations for Jean (U-K-U-L-P):");
        for (Map.Entry<String, Integer> entry : postScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        // 2. Friend recommendation (U-K-U-K-U)
        Map<String, Integer> friendScores = metapath.recommendFriendsMetapath("Jean");
        System.out.println("\nMetapath Friend Recommendations for Jean (U-K-U-K-U):");
        for (Map.Entry<String, Integer> entry : friendScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        // 3. Share interest (U-L-P-L-U)
        Map<String, Integer> interestScores = metapath.recommendShareInterestMetapath("Jean");
        System.out.println("\nMetapath Share Interest Recommendations for Jean (U-L-P-L-U):");
        for (Map.Entry<String, Integer> entry : interestScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        // ---- GUI ----
        Scene scene = new Scene(
                new SocialGraphView(graph, likedPosts),
                800, 600
        );
        primaryStage.setTitle("Social Media Recommendation - BFS & Metapath");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}