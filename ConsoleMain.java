package socialmedia;

import java.util.*;

public class ConsoleMain {

    private static Graph<user> graph;
    private static Map<String, Set<String>> likedPosts; // user -> set of posts
    private static List<String> postNames = Arrays.asList("Food Post", "Sports Post", "Technology Post",
                                                          "Memes Post", "News Post", "DIY Post");
    private static Scanner scanner = new Scanner(System.in);
    private static Set<String> occupiedCoords = new HashSet<>();

    public static void main(String[] args) {
        // ----- Build the initial graph -----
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
            {1, 3}, {3, 1}, // Henry-Bob
            {3, 7}, {7, 3}, // Bob-Kevin
            {0, 2}, {2, 0}, // Jean-James
            {2, 4}, {4, 2}, // James-Louis
            {6, 5}, {5, 6}, // Alvin-John
            {5, 8}, {8, 5}, // John-Lamelo
            {8, 9}, {9, 8}, // Lamelo-Steven
            {10, 11}, {11, 10}, // Anthony-Jordan
            {11, 12}, {12, 11}, // Jordan-Rose
            {12, 13}, {13, 12}, // Rose-Jerome
            {6, 10}, {10, 6},   // Alvin-Anthony
            {3, 2}, {2, 3},     // Bob-James
            {2, 5}, {5, 2},     // James-John
            {5, 11}, {11, 5},   // John-Jordan
            {4, 8}, {8, 4},     // Louis-Lamelo
            {8, 12}, {12, 8},   // Lamelo-Rose
            {9, 13}, {13, 9}    // Steven-Jerome
        };

        graph = new UnweightedGraph<>(vertices, edges);

        likedPosts = new HashMap<>();
        // Helper to add multiple likes
        addLikeToUser("Jean", "Food Post");
        addLikeToUser("James", "Food Post");
        addLikeToUser("Henry", "Food Post");
        addLikeToUser("Henry", "Sports Post");
        addLikeToUser("Bob", "Sports Post");
        addLikeToUser("Louis", "Technology Post");
        addLikeToUser("Louis", "Memes Post");
        addLikeToUser("Kevin", "Technology Post");
        addLikeToUser("Kevin", "Sports Post");
        addLikeToUser("Alvin", "Food Post");
        addLikeToUser("Alvin", "DIY Post");
        addLikeToUser("John", "News Post");
        addLikeToUser("John", "Technology Post");
        addLikeToUser("Lamelo", "Technology Post");
        addLikeToUser("Steven", "Technology Post");
        addLikeToUser("Anthony", "DIY Post");
        addLikeToUser("Jordan", "Food Post");
        addLikeToUser("Jordan", "News Post");
        addLikeToUser("Rose", "News Post");
        addLikeToUser("Jerome", "Memes Post");

        updateOccupiedCoords();

        // ----- Main menu loop -----
        while (true) {
            System.out.println("\n============================================");
            System.out.println("  SOCIAL MEDIA RECOMMENDATION SYSTEM");
            System.out.println("============================================");
            System.out.println("1. Run recommendation");
            System.out.println("2. Add a new user");
            System.out.println("3. Add a friendship (Knows)");
            System.out.println("4. Add a 'Likes' relationship");
            System.out.println("5. Display graph model (text)");
            System.out.println("6. Display graph in new window (GUI)");
            System.out.println("7. Remove a user");
            System.out.println("8. Remove a friendship");
            System.out.println("9. Remove a 'Likes' relationship");
            System.out.println("10. Exit");
            System.out.print("Choose an option (1-10): ");
            String choiceStr = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1:
                    runRecommendationMenu();
                    break;
                case 2:
                    addUser();
                    break;
                case 3:
                    addFriendship();
                    break;
                case 4:
                    addLike();
                    break;
                case 5:
                    displayGraphModel();
                    break;
                case 6:
                    openGraphWindow();
                    break;
                case 7:
                    removeUser();
                    break;
                case 8:
                    removeFriendship();
                    break;
                case 9:
                    removeLike();
                    break;
                case 10:
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // ---------- Helper for adding likes ----------
    private static void addLikeToUser(String user, String post) {
        likedPosts.computeIfAbsent(user, k -> new HashSet<>()).add(post);
    }

    // ---------- Recommendation sub-menu ----------
    private static void runRecommendationMenu() {
        String targetUser = promptTargetUser();
        int algoChoice = promptAlgorithm();
        int maxHop = 2;
        if (algoChoice == 1) {
            maxHop = promptMaxHop();
        }
        runRecommendation(targetUser, algoChoice, maxHop);
    }

    private static String promptTargetUser() {
        System.out.println("Available users: " + getUserNames());
        while (true) {
            System.out.print("Enter target user name: ");
            String input = scanner.nextLine().trim();
            if (getUserNames().contains(input)) {
                return input;
            }
            System.out.println("Invalid user. Please choose from: " + getUserNames());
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
            case 1:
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

            case 2:
                MetapathRecommender metapath = new MetapathRecommender(graph, likedPosts);
                Map<String, Integer> postScores = metapath.recommendPostsMetapath(targetUser);
                printScores("Posts liked by friends (score = number of friends who like it)", postScores);
                break;

            case 3:
                metapath = new MetapathRecommender(graph, likedPosts);
                Map<String, Integer> friendScores = metapath.recommendFriendsMetapath(targetUser);
                printScores("Friend-of-friends (score = number of paths)", friendScores);
                break;

            case 4:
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

    // ---------- Add functions ----------
    private static void addUser() {
        System.out.print("Enter new user name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        if (getUserNames().contains(name)) {
            System.out.println("User '" + name + "' already exists.");
            return;
        }

        int[] coords = findAvailableCoordinate();
        user newUser = new user(name, coords[0], coords[1]);
        graph.addVertex(newUser);
        updateOccupiedCoords();
        System.out.println("User '" + name + "' added at (" + coords[0] + ", " + coords[1] + ").");
    }

    private static void addFriendship() {
        List<String> userNames = getUserNames();
        if (userNames.size() < 2) {
            System.out.println("Need at least two users to create a friendship.");
            return;
        }

        System.out.print("Enter first user name: ");
        String name1 = scanner.nextLine().trim();
        System.out.print("Enter second user name: ");
        String name2 = scanner.nextLine().trim();

        if (!userNames.contains(name1) || !userNames.contains(name2)) {
            System.out.println("One or both users do not exist.");
            return;
        }
        if (name1.equals(name2)) {
            System.out.println("Cannot add friendship with self.");
            return;
        }

        int index1 = graph.getIndex(findUser(name1));
        int index2 = graph.getIndex(findUser(name2));

        boolean added1 = graph.addEdge(index1, index2);
        boolean added2 = graph.addEdge(index2, index1);
        if (added1 && added2) {
            System.out.println("Friendship added between " + name1 + " and " + name2 + ".");
        } else {
            System.out.println("Friendship already exists or could not be added.");
        }
    }

    private static void addLike() {
        List<String> userNames = getUserNames();
        if (userNames.isEmpty()) {
            System.out.println("No users exist.");
            return;
        }

        System.out.print("Enter user name: ");
        String userName = scanner.nextLine().trim();
        if (!userNames.contains(userName)) {
            System.out.println("User not found.");
            return;
        }

        System.out.println("Available posts: " + postNames);
        System.out.print("Enter post name: ");
        String post = scanner.nextLine().trim();
        if (!postNames.contains(post)) {
            System.out.println("Invalid post. Available posts: " + postNames);
            return;
        }

        addLikeToUser(userName, post);
        System.out.println(userName + " now likes '" + post + "'.");
    }

    // ---------- Remove functions ----------
    private static void removeUser() {
        List<String> userNames = getUserNames();
        if (userNames.isEmpty()) {
            System.out.println("No users to remove.");
            return;
        }

        System.out.print("Enter user name to remove: ");
        String name = scanner.nextLine().trim();
        if (!userNames.contains(name)) {
            System.out.println("User not found.");
            return;
        }

        List<user> remainingUsers = new ArrayList<>();
        for (user u : graph.getVertices()) {
            if (!u.getName().equals(name)) {
                remainingUsers.add(u);
            }
        }

        List<AbstractGraph.Edge> edgeList = new ArrayList<>();
        for (int i = 0; i < graph.getSize(); i++) {
            user u = graph.getVertex(i);
            if (u.getName().equals(name)) continue;
            List<Integer> neighbors = graph.getNeighbors(i);
            for (int v : neighbors) {
                user w = graph.getVertex(v);
                if (w.getName().equals(name)) continue;
                if (i < v) {
                    int uIndex = remainingUsers.indexOf(u);
                    int wIndex = remainingUsers.indexOf(w);
                    edgeList.add(new AbstractGraph.Edge(uIndex, wIndex));
                }
            }
        }

        graph = new UnweightedGraph<>(remainingUsers, edgeList);
        likedPosts.remove(name);
        updateOccupiedCoords();
        System.out.println("User '" + name + "' removed successfully.");
    }

    private static void removeFriendship() {
        List<String> userNames = getUserNames();
        if (userNames.size() < 2) {
            System.out.println("Not enough users.");
            return;
        }

        System.out.print("Enter first user name: ");
        String name1 = scanner.nextLine().trim();
        System.out.print("Enter second user name: ");
        String name2 = scanner.nextLine().trim();

        if (!userNames.contains(name1) || !userNames.contains(name2)) {
            System.out.println("One or both users do not exist.");
            return;
        }
        if (name1.equals(name2)) {
            System.out.println("Cannot remove friendship with self.");
            return;
        }

        int index1 = graph.getIndex(findUser(name1));
        int index2 = graph.getIndex(findUser(name2));

        AbstractGraph<user> ag = (AbstractGraph<user>) graph;
        boolean removed1 = ag.neighbors.get(index1).removeIf(e -> e.v == index2);
        boolean removed2 = ag.neighbors.get(index2).removeIf(e -> e.v == index1);

        if (removed1 && removed2) {
            System.out.println("Friendship between " + name1 + " and " + name2 + " removed.");
        } else {
            System.out.println("Friendship did not exist.");
        }
    }

    private static void removeLike() {
        List<String> userNames = getUserNames();
        if (userNames.isEmpty()) {
            System.out.println("No users.");
            return;
        }

        System.out.print("Enter user name: ");
        String userName = scanner.nextLine().trim();
        if (!userNames.contains(userName)) {
            System.out.println("User not found.");
            return;
        }

        Set<String> posts = likedPosts.get(userName);
        if (posts == null || posts.isEmpty()) {
            System.out.println("User does not like any post.");
            return;
        }

        System.out.println("Liked posts: " + posts);
        System.out.print("Enter post name to remove: ");
        String post = scanner.nextLine().trim();
        if (!posts.contains(post)) {
            System.out.println("User does not like that post.");
            return;
        }

        posts.remove(post);
        if (posts.isEmpty()) {
            likedPosts.remove(userName);
        }
        System.out.println("Removed like for '" + post + "' from " + userName + ".");
    }

    // ---------- Display graph model (text) ----------
    private static void displayGraphModel() {
        System.out.println("\n=== GRAPH MODEL (TEXT) ===");

        System.out.println("\n[1] Nodes:");
        List<String> userNames = getUserNames();
        System.out.println("  Users (" + graph.getSize() + "): " + userNames);
        System.out.println("  Posts: " + postNames);

        System.out.println("\n[2] Adjacency Lists (Type-Indexed):");
        System.out.println("\n--- Users ---");
        for (user u : graph.getVertices()) {
            String name = u.getName();
            System.out.println(name + ":");
            List<String> friends = new ArrayList<>();
            int idx = graph.getIndex(u);
            for (int v : graph.getNeighbors(idx)) {
                friends.add(graph.getVertex(v).getName());
            }
            System.out.println("  Knows: " + (friends.isEmpty() ? "(none)" : String.join(", ", friends)));
            Set<String> liked = likedPosts.get(name);
            System.out.println("  Likes: " + (liked == null || liked.isEmpty() ? "(none)" : String.join(", ", liked)));
        }

        System.out.println("\n--- Posts ---");
        for (String post : postNames) {
            List<String> likers = new ArrayList<>();
            for (Map.Entry<String, Set<String>> entry : likedPosts.entrySet()) {
                if (entry.getValue().contains(post)) {
                    likers.add(entry.getKey());
                }
            }
            System.out.println(post + ":");
            System.out.println("  Liked by: " + (likers.isEmpty() ? "(none)" : String.join(", ", likers)));
        }
    }

    // ---------- Launch new GUI window ----------
    private static void openGraphWindow() {
        System.out.println("Opening new graph window...");
        GraphDisplay.showGraph(graph, likedPosts);
    }

    // ---------- Coordinate management ----------
    private static void updateOccupiedCoords() {
        occupiedCoords.clear();
        for (user u : graph.getVertices()) {
            occupiedCoords.add(u.getX() + "," + u.getY());
        }
        for (int[] coords : SocialGraphView.POST_COORDS.values()) {
            occupiedCoords.add(coords[0] + "," + coords[1]);
        }
    }

    private static int[] findAvailableCoordinate() {
        int baseX = 700, baseY = 550;
        int stepX = 80, stepY = 80;
        for (int attempt = 0; attempt < 100; attempt++) {
            int offsetX = (attempt % 5) * stepX;
            int offsetY = (attempt / 5) * stepY;
            int x = baseX + (attempt % 2 == 0 ? offsetX : -offsetX);
            int y = baseY + (attempt % 3 == 0 ? offsetY : -offsetY);
            x = Math.max(50, Math.min(750, x));
            y = Math.max(50, Math.min(550, y));
            String key = x + "," + y;
            if (!occupiedCoords.contains(key)) {
                occupiedCoords.add(key);
                return new int[]{x, y};
            }
        }
        int x = 700 + new Random().nextInt(200);
        int y = 550 + new Random().nextInt(200);
        occupiedCoords.add(x + "," + y);
        return new int[]{x, y};
    }

    // ---------- Utility methods ----------
    private static user findUser(String name) {
        for (user u : graph.getVertices()) {
            if (u.getName().equals(name)) return u;
        }
        return null;
    }

    private static List<String> getUserNames() {
        List<String> names = new ArrayList<>();
        for (user u : graph.getVertices()) {
            names.add(u.getName());
        }
        return names;
    }
}
