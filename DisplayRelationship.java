package socialmedia;

import java.util.*;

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
            new user("Kevin", 610, 180),
            new user("Lamelo", 610, 520),
            new user("Steven", 820, 520),
            new user("Anthony", 190, 680),
            new user("Jordan", 400, 680),
            new user("Rose", 610, 680),
            new user("Jerome", 820, 680)
        };

        int[][] edges = {
            {1, 3}, {3, 1},
            {3, 7}, {7, 3},
            {0, 2}, {2, 0},
            {2, 4}, {4, 2},
            {6, 5}, {5, 6},
            {5, 8}, {8, 5},
            {8, 9}, {9, 8},
            {10, 11}, {11, 10},
            {11, 12}, {12, 11},
            {12, 13}, {13, 12},
            {6, 10}, {10, 6},
            {3, 2}, {2, 3},
            {2, 5}, {5, 2},
            {5, 11}, {11, 5},
            {4, 8}, {8, 4},
            {8, 12}, {12, 8},
            {9, 13}, {13, 9}
        };

        Graph<user> graph = new UnweightedGraph<>(vertices, edges);

        Map<String, Set<String>> likedPosts = new HashMap<>();
        // Helper to add multiple likes
        addLike(likedPosts, "Jean", "Food Post");
        addLike(likedPosts, "James", "Food Post");
        addLike(likedPosts, "Henry", "Food Post");
        addLike(likedPosts, "Henry", "Sports Post");
        addLike(likedPosts, "Bob", "Sports Post");
        addLike(likedPosts, "Louis", "Technology Post");
        addLike(likedPosts, "Louis", "Memes Post");
        addLike(likedPosts, "Kevin", "Technology Post");
        addLike(likedPosts, "Kevin", "Sports Post");
        addLike(likedPosts, "Alvin", "Food Post");
        addLike(likedPosts, "Alvin", "DIY Post");
        addLike(likedPosts, "John", "News Post");
        addLike(likedPosts, "John", "Technology Post");
        addLike(likedPosts, "Lamelo", "Technology Post");
        addLike(likedPosts, "Steven", "Technology Post");
        addLike(likedPosts, "Anthony", "DIY Post");
        addLike(likedPosts, "Jordan", "Food Post");
        addLike(likedPosts, "Jordan", "News Post");
        addLike(likedPosts, "Rose", "News Post");
        addLike(likedPosts, "Jerome", "Memes Post");

        // ---- BFS Recommendations ----
        System.out.println("======== BFS RECOMMENDATIONS ========");
        List<String> bfsRecommendations = SocialMediaBFS.recommendPosts(
                graph, likedPosts, "Jean", 2);
        System.out.println("\nFinal BFS recommendation for Jean:");
        for (String post : bfsRecommendations) {
            System.out.println("- Recommend " + post + " to Jean");
        }

        // ---- Metapath Recommendations ----
        System.out.println("\n======== METAPATH RECOMMENDATIONS ========");
        MetapathRecommender metapath = new MetapathRecommender(graph, likedPosts);
        Map<String, Integer> postScores = metapath.recommendPostsMetapath("Jean");
        System.out.println("\nMetapath Post Recommendations for Jean (U-K-U-L-P):");
        for (Map.Entry<String, Integer> entry : postScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        Map<String, Integer> friendScores = metapath.recommendFriendsMetapath("Jean");
        System.out.println("\nMetapath Friend Recommendations for Jean (U-K-U-K-U):");
        for (Map.Entry<String, Integer> entry : friendScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        Map<String, Integer> interestScores = metapath.recommendShareInterestMetapath("Jean");
        System.out.println("\nMetapath Share Interest Recommendations for Jean (U-L-P-L-U):");
        for (Map.Entry<String, Integer> entry : interestScores.entrySet()) {
            System.out.println("  " + entry.getKey() + " (score: " + entry.getValue() + ")");
        }

        // ---- GUI ----
        Scene scene = new Scene(new SocialGraphView(graph, likedPosts), 1000, 800);
        primaryStage.setTitle("Social Media Recommendation - BFS & Metapath");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private static void addLike(Map<String, Set<String>> map, String user, String post) {
        map.computeIfAbsent(user, k -> new HashSet<>()).add(post);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
