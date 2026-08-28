package socialmedia;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.*;

public class SocialMediaMain extends Application {

    private Graph<user> graph;
    private Map<String, String> likedPosts; // user -> post
    private SocialGraphView graphView;

    // UI controls
    private ComboBox<String> userCombo;
    private ComboBox<String> algoCombo;
    private TextField hopField;
    private TextArea resultArea;

    @Override
    public void start(Stage primaryStage) {
        // ----- Build the graph (same as before) -----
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

        graph = new UnweightedGraph<>(vertices, edges);

        likedPosts = new HashMap<>();
        likedPosts.put("Jean", "Food Post");
        likedPosts.put("Henry", "Food Post");
        likedPosts.put("Bob", "Sports Post");
        likedPosts.put("Louis", "Technology Post");
        likedPosts.put("Kevin", "Technology Post");

        // ----- Create the graph view -----
        graphView = new SocialGraphView(graph, likedPosts);

        // ----- Control Panel -----
        VBox controls = new VBox(10);
        controls.setPadding(new Insets(15));
        controls.setStyle("-fx-background-color: #f4f4f4;");

        // User selection
        Label userLabel = new Label("Target User:");
        userCombo = new ComboBox<>();
        for (user u : graph.getVertices()) {
            userCombo.getItems().add(u.getName());
        }
        userCombo.setValue("Jean");

        // Algorithm selection
        Label algoLabel = new Label("Algorithm:");
        algoCombo = new ComboBox<>();
        algoCombo.getItems().addAll(
                "BFS (Posts)",
                "Metapath Posts (U-K-U-L-P)",
                "Metapath Friends (U-K-U-K-U)",
                "Metapath Share Interest (U-L-P-L-U)"
        );
        algoCombo.setValue("BFS (Posts)");

        // Max hop (only for BFS)
        Label hopLabel = new Label("Max Hop (BFS only):");
        hopField = new TextField("2");
        hopField.setPrefWidth(60);

        // Recommend button
        Button recommendBtn = new Button("Recommend");
        recommendBtn.setOnAction(e -> runRecommendation());

        // Result area
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(200);
        resultArea.setWrapText(true);

        // Assemble controls
        controls.getChildren().addAll(
                userLabel, userCombo,
                algoLabel, algoCombo,
                hopLabel, hopField,
                recommendBtn,
                new Label("Results:"),
                resultArea
        );

        // ----- Main layout: Graph on left, controls on right -----
        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(graphView, controls);
        splitPane.setDividerPositions(0.7); // 70% graph, 30% controls

        Scene scene = new Scene(splitPane, 1100, 700);
        primaryStage.setTitle("Social Media Recommendation System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void runRecommendation() {
        String targetUser = userCombo.getValue();
        if (targetUser == null) return;

        String algorithm = algoCombo.getValue();
        int maxHop;
        try {
            maxHop = Integer.parseInt(hopField.getText());
        } catch (NumberFormatException e) {
            maxHop = 2;
        }

        // Clear previous highlights
        graphView.clearHighlights();

        // Build result string
        StringBuilder sb = new StringBuilder();
        sb.append("Recommendations for ").append(targetUser).append("\n");
        sb.append("Algorithm: ").append(algorithm).append("\n");
        sb.append("----------------------------------------\n");

        Map<String, Integer> scores = new LinkedHashMap<>();
        Set<String> highlightNodes = new HashSet<>();

        if (algorithm.equals("BFS (Posts)")) {
            // BFS returns list of recommended posts (no scores)
            List<String> posts = SocialMediaBFS.recommendPosts(
                    graph, likedPosts, targetUser, maxHop);
            sb.append("Recommended posts:\n");
            for (String post : posts) {
                sb.append("  • ").append(post).append("\n");
                highlightNodes.add(post); // posts are nodes in the view
            }
            // BFS does not provide scores, so we just list them.
            // We'll highlight the post nodes.

        } else {
            MetapathRecommender metapath = new MetapathRecommender(graph, likedPosts);
            Map<String, Integer> result = null;

            switch (algorithm) {
                case "Metapath Posts (U-K-U-L-P)":
                    result = metapath.recommendPostsMetapath(targetUser);
                    sb.append("Metapath Posts (scored by number of friends who like it):\n");
                    break;
                case "Metapath Friends (U-K-U-K-U)":
                    result = metapath.recommendFriendsMetapath(targetUser);
                    sb.append("Metapath Friends (friends-of-friends, scored by path count):\n");
                    break;
                case "Metapath Share Interest (U-L-P-L-U)":
                    result = metapath.recommendShareInterestMetapath(targetUser);
                    sb.append("Metapath Share Interest (users with common likes, scored by shared posts):\n");
                    break;
            }

            if (result != null) {
                scores = result;
                if (scores.isEmpty()) {
                    sb.append("  No recommendations found.\n");
                } else {
                    for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                        sb.append("  • ").append(entry.getKey())
                                .append(" (score: ").append(entry.getValue()).append(")\n");
                        highlightNodes.add(entry.getKey());
                    }
                }
            }
        }

        // Show results
        resultArea.setText(sb.toString());

        // Highlight recommended nodes (if they exist in the graph view)
        if (!highlightNodes.isEmpty()) {
            Map<String, Color> highlightMap = new HashMap<>();
            // Use a distinct color, e.g., orange or red
            for (String name : highlightNodes) {
                highlightMap.put(name, Color.ORANGERED);
            }
            graphView.setHighlights(highlightMap);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}