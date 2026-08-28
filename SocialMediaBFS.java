package socialmedia;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class SocialMediaBFS {

    public static List<String> recommendPosts(Graph<user> graph,
            Map<String, String> likedPosts,
            String user,
            int maxHop) {

        List<String> recommendations = new ArrayList<>();

        int start = graph.getIndex(findPerson(graph, user));

        boolean[] visited = new boolean[graph.getSize()];
        int[] distance = new int[graph.getSize()];

        LinkedList<Integer> queue = new LinkedList<>();

        queue.offer(start);
        visited[start] = true;

        String userLikedPost = likedPosts.get(user);

        System.out.println("BFS Search Order:");

        while (!queue.isEmpty()) {
            int current = queue.poll();
            String currentPerson = graph.getVertex(current).getName();

            System.out.println(currentPerson
                    + " (hop " + distance[current] + ")");

            if (distance[current] > 0 && distance[current] <= maxHop) {
                String post = likedPosts.get(currentPerson);

                if (post != null
                        && !post.equals(userLikedPost)
                        && !recommendations.contains(post)) {

                    recommendations.add(post);

                    System.out.println("Recommend \"" + post + "\" to " + user
                            + " because " + currentPerson + " likes it."
                            + " Distance: " + distance[current] + " hop(s).");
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

    public static user findPerson(Graph<user> graph, String name) {
        for (user person : graph.getVertices()) {
            if (person.getName().equals(name)) {
                return person;
            }
        }

        return null;
    }
}