package socialmedia;

import java.util.*;

public class ConsoleMain {

    private static Graph<user> graph;
    private static Map<String, String> likedPosts; // user -> post
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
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

        // ----- Main menu loop -----
        while (true) {
            System.out.println("\n============================================");
            System.out.println("  SOCIAL MEDIA RECOMMENDATION SYSTEM");
            System.out.println("============================================");
            System.out.println("Available users: " + getUserNames());
            System.out.println("--------------------------------------------");

            // 1. Choose target user
            String targetUser = promptTargetUser();

            // 2. Choose algorithm
            int algoChoice = promptAlgorithm();

            // 3. If BFS, ask for max hop
            int maxHop = 2; // default
            if (algoChoice == 1) {
                maxHop = promptMaxHop();
            }

            // 4. Run the selected algorithm and display results
            runRecommendation(targetUser, algoChoice, maxHop);

            // 5. Ask to continue or exit
            System.out.print("\nRun another recommendation? (y/n): ");
            String again = scanner.nextLine().trim().toLowerCase();
            if (!again.equals("y")) {
                System.out.println("Goodbye!");
                break;
            }
        }
        scanner.close();
    }

    private static String promptTargetUser() {
        List<String> userNames = getUserNames();
        while (true) {
            System.out.print("Enter target user name: ");
            String input = scanner.nextLine().trim();
            if (userNames.contains(input)) {
                return input;
            }
            System.out.println("Invalid user. Please choose from: " + userNames);
        }
    }

    private static int promptAlgorithm() {
        System.out.println("\nAlgorithms:");
        System.out.println("  1. BFS (Posts)");
        System.out.println("  2. Metapath Posts (U-K-U-L-P)");
        System.out.println("  3. Metapath Friends (U-K-U-K-U)");
        System.out.println("  4. Metapath Share Interest (U-L-P-L-U)");
        while (true) {
            System.out.print("Choose algorithm (1-4): ");
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 4) return choice;
            } catch (NumberFormatException ignored) {}
            System.out.println("Please enter a number between 1 and 4.");
        }
    }

    private static int promptMaxHop() {
        while (true) {
            System.out.print("Enter maximum hop count (e.g., 2): ");
            String input = scanner.nextLine().trim();
            try {
                int hop = Integer.parseInt(input);
                if (hop >= 1) return hop;
            } catch (NumberFormatException ignored) {}
            System.out.println("Please enter a positive integer.");
        }
    }

    private static void runRecommendation(String targetUser, int algoChoice, int maxHop) {
        System.out.println("\n--- Results for " + targetUser + " ---");
        System.out.println("Algorithm: " + getAlgoName(algoChoice));

        switch (algoChoice) {
            case 1: // BFS
                List<String> bfsPosts = SocialMediaBFS.recommendPosts(
                        graph, likedPosts, targetUser, maxHop);
                if (bfsPosts.isEmpty()) {
                    System.out.println("No post recommendations found.");
                } else {
                    System.out.println("Recommended posts:");
                    for (String post : bfsPosts) {
                        System.out.println("  • " + post);
                    }
                }
                break;

            case 2: // Metapath Posts
                MetapathRecommender metapath = new MetapathRecommender(graph, likedPosts);
                Map<String, Integer> postScores = metapath.recommendPostsMetapath(targetUser);
                printScores("Posts liked by friends (score = number of friends who like it)", postScores);
                break;

            case 3: // Metapath Friends
                metapath = new MetapathRecommender(graph, likedPosts);
                Map<String, Integer> friendScores = metapath.recommendFriendsMetapath(targetUser);
                printScores("Friend-of-friends (score = number of paths)", friendScores);
                break;

            case 4: // Metapath Share Interest
                metapath = new MetapathRecommender(graph, likedPosts);
                Map<String, Integer> interestScores = metapath.recommendShareInterestMetapath(targetUser);
                printScores("Users with shared interests (score = shared post count)", interestScores);
                break;

            default:
                System.out.println("Unknown algorithm.");
        }
    }

    private static void printScores(String description, Map<String, Integer> scores) {
        if (scores.isEmpty()) {
            System.out.println("No recommendations found.");
        } else {
            System.out.println(description + ":");
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                System.out.println("  • " + entry.getKey() + " (score: " + entry.getValue() + ")");
            }
        }
    }

    private static String getAlgoName(int choice) {
        switch (choice) {
            case 1: return "BFS (Posts)";
            case 2: return "Metapath Posts (U-K-U-L-P)";
            case 3: return "Metapath Friends (U-K-U-K-U)";
            case 4: return "Metapath Share Interest (U-L-P-L-U)";
            default: return "Unknown";
        }
    }

    private static List<String> getUserNames() {
        List<String> names = new ArrayList<>();
        for (user u : graph.getVertices()) {
            names.add(u.getName());
        }
        return names;
    }
}