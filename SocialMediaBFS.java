package socialmedia;

import java.util.*;

public class SocialMediaBFS {

    public static List<String> recommendPosts(Graph<user> graph,
                                              Map<String, Set<String>> likedPosts,
                                              String user,
                                              int maxHop) {
        List<String> recommendations = new ArrayList<>();
        int start = graph.getIndex(findPerson(graph, user));
        if (start == -1) return recommendations;

        boolean[] visited = new boolean[graph.getSize()];
        int[] distance = new int[graph.getSize()];
        LinkedList<Integer> queue = new LinkedList<>();

        queue.offer(start);
        visited[start] = true;

        Set<String> userLikedPosts = likedPosts.getOrDefault(user, new HashSet<>());

        System.out.println("BFS Search Order:");
        while (!queue.isEmpty()) {
            int current = queue.poll();
            String currentPerson = graph.getVertex(current).getName();
            System.out.println(currentPerson + " (hop " + distance[current] + ")");

            if (distance[current] > 0 && distance[current] <= maxHop) {
                Set<String> posts = likedPosts.get(currentPerson);
                if (posts != null) {
                    for (String post : posts) {
                        if (!userLikedPosts.contains(post) && !recommendations.contains(post)) {
                            recommendations.add(post);
                            System.out.println("Recommend \"" + post + "\" to " + user
                                    + " because " + currentPerson + " likes it."
                                    + " Distance: " + distance[current] + " hop(s).");
                        }
                    }
                }
            }

            if (distance[current] < maxHop) {
                for (int neighbour : graph.getNeighbors(current)) {
                    if (!visited[neighbour]) {
                        visited[neighbour] = true;
                        distance[neighbour] = distance[current] + 1;
                        queue.offer(neighbour);
                    }
                }
            }
        }
        return recommendations;
    }

    private static user findPerson(Graph<user> graph, String name) {
        for (user u : graph.getVertices()) {
            if (u.getName().equals(name)) return u;
        }
        return null;
    }
}
