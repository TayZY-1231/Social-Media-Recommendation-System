package socialmedia;

import java.util.*;

public class MetapathRecommender {
    private Graph<user> graph;
    private Map<String, Set<String>> likedPosts;

    public MetapathRecommender(Graph<user> graph, Map<String, Set<String>> likedPosts) {
        this.graph = graph;
        this.likedPosts = likedPosts;
    }

    public Map<String, Integer> recommendPostsMetapath(String targetUser) {
        Map<String, Integer> postScores = new HashMap<>();
        user target = findUser(targetUser);
        if (target == null) return postScores;

        Set<String> targetLiked = getLikedPosts(targetUser);
        for (user friend : getFriends(target)) {
            Set<String> friendPosts = getLikedPosts(friend.getName());
            for (String post : friendPosts) {
                if (!targetLiked.contains(post)) {
                    postScores.put(post, postScores.getOrDefault(post, 0) + 1);
                }
            }
        }
        return sortByValueDescending(postScores);
    }

    public Map<String, Integer> recommendFriendsMetapath(String targetUser) {
        Map<String, Integer> friendScores = new HashMap<>();
        user target = findUser(targetUser);
        if (target == null) return friendScores;

        Set<String> existingFriends = new HashSet<>();
        for (user f : getFriends(target)) existingFriends.add(f.getName());
        existingFriends.add(targetUser);

        for (user friend : getFriends(target)) {
            for (user candidate : getFriends(friend)) {
                if (!existingFriends.contains(candidate.getName())) {
                    friendScores.put(candidate.getName(),
                            friendScores.getOrDefault(candidate.getName(), 0) + 1);
                }
            }
        }
        return sortByValueDescending(friendScores);
    }

    public Map<String, Integer> recommendShareInterestMetapath(String targetUser) {
        Map<String, Integer> interestScores = new HashMap<>();
        user target = findUser(targetUser);
        if (target == null) return interestScores;

        Set<String> existingFriends = new HashSet<>();
        for (user f : getFriends(target)) existingFriends.add(f.getName());
        existingFriends.add(targetUser);

        Set<String> targetLiked = getLikedPosts(targetUser);
        for (String post : targetLiked) {
            for (user u : getUsersWhoLike(post)) {
                if (!existingFriends.contains(u.getName()) && !u.equals(target)) {
                    interestScores.put(u.getName(),
                            interestScores.getOrDefault(u.getName(), 0) + 1);
                }
            }
        }
        return sortByValueDescending(interestScores);
    }

    // ----- helpers -----
    private user findUser(String name) {
        for (user u : graph.getVertices()) {
            if (u.getName().equals(name)) return u;
        }
        return null;
    }

    private List<user> getFriends(user u) {
        List<user> friends = new ArrayList<>();
        int index = graph.getIndex(u);
        if (index == -1) return friends;
        for (int v : graph.getNeighbors(index)) {
            friends.add(graph.getVertex(v));
        }
        return friends;
    }

    private Set<String> getLikedPosts(String userName) {
        Set<String> posts = likedPosts.get(userName);
        return posts == null ? new HashSet<>() : new HashSet<>(posts);
    }

    private List<user> getUsersWhoLike(String post) {
        List<user> users = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : likedPosts.entrySet()) {
            if (entry.getValue().contains(post)) {
                user u = findUser(entry.getKey());
                if (u != null) users.add(u);
            }
        }
        return users;
    }

    private <K> Map<K, Integer> sortByValueDescending(Map<K, Integer> map) {
        List<Map.Entry<K, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));
        Map<K, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<K, Integer> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }
}
