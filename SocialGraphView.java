package socialmedia;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.util.*;

public class SocialGraphView extends Pane {

    private Graph<? extends Displayable> graph;
    private Map<String, String> likedPosts; // user -> post

    // Store references to drawn circles for later highlight updates
    private Map<String, Circle> userCircles = new HashMap<>();
    private Map<String, Circle> postCircles = new HashMap<>();

    public SocialGraphView(Graph<? extends Displayable> graph,
                           Map<String, String> likedPosts) {
        this.graph = graph;
        this.likedPosts = likedPosts;
        drawGraph();
    }

    private void drawGraph() {
        // Clear any existing children
        getChildren().clear();
        userCircles.clear();
        postCircles.clear();

        drawRelationships();
        drawLikes();
        drawPeople();
        drawPosts();
    }

    private void drawRelationships() {
        for (int i = 0; i < graph.getSize(); i++) {
            List<Integer> neighbors = graph.getNeighbors(i);
            for (int v : neighbors) {
                if (i < v) { // draw undirected once
                    int x1 = graph.getVertex(i).getX();
                    int y1 = graph.getVertex(i).getY();
                    int x2 = graph.getVertex(v).getX();
                    int y2 = graph.getVertex(v).getY();

                    Line line = new Line(x1, y1, x2, y2);
                    line.setStroke(Color.BLACK);

                    Text label = new Text(
                            (x1 + x2) / 2,
                            (y1 + y2) / 2,
                            "Knows"
                    );
                    getChildren().addAll(line, label);
                }
            }
        }
    }

    private void drawLikes() {
        for (int i = 0; i < graph.getSize(); i++) {
            String person = graph.getVertex(i).getName();
            String post = likedPosts.get(person);
            if (post != null) {
                int x1 = graph.getVertex(i).getX();
                int y1 = graph.getVertex(i).getY();
                int x2 = getPostX(post);
                int y2 = getPostY(post);

                Line line = new Line(x1, y1, x2, y2);
                line.setStroke(Color.DARKBLUE);
                line.getStrokeDashArray().addAll(8.0, 5.0);

                Text label = new Text(
                        (x1 + x2) / 2,
                        (y1 + y2) / 2,
                        "Likes"
                );
                getChildren().addAll(line, label);
            }
        }
    }

    private void drawPeople() {
        for (int i = 0; i < graph.getSize(); i++) {
            int x = graph.getVertex(i).getX();
            int y = graph.getVertex(i).getY();
            String name = graph.getVertex(i).getName();

            Circle circle = new Circle(x, y, 35);
            circle.setFill(Color.LIGHTBLUE);
            circle.setStroke(Color.BLACK);
            circle.setUserData(name); // store name for later lookup

            Text text = new Text(x - 18, y + 5, name);
            getChildren().addAll(circle, text);

            userCircles.put(name, circle);
        }
    }

    private void drawPosts() {
        String[] posts = {"Food Post", "Sports Post", "Technology Post"};

        for (String post : posts) {
            int x = getPostX(post);
            int y = getPostY(post);

            Circle circle = new Circle(x, y, 42);
            circle.setFill(Color.LIGHTYELLOW);
            circle.setStroke(Color.BLACK);
            circle.setUserData(post);

            Text text;
            if (post.equals("Technology Post")) {
                text = new Text(x - 32, y, "Technology");
                Text text2 = new Text(x - 12, y + 15, "Post");
                getChildren().addAll(circle, text, text2);
            } else {
                text = new Text(x - 25, y + 5, post);
                getChildren().addAll(circle, text);
            }

            postCircles.put(post, circle);
        }
    }

    // ----- Highlight support -----
    public void setHighlights(Map<String, Color> highlights) {
        // Reset all to default colors first
        clearHighlights();

        // Apply new highlights
        for (Map.Entry<String, Color> entry : highlights.entrySet()) {
            String name = entry.getKey();
            Color color = entry.getValue();

            Circle c = userCircles.get(name);
            if (c != null) {
                c.setFill(color);
                c.setStroke(Color.RED);
                c.setStrokeWidth(3);
            } else {
                c = postCircles.get(name);
                if (c != null) {
                    c.setFill(color);
                    c.setStroke(Color.RED);
                    c.setStrokeWidth(3);
                }
            }
        }
    }

    public void clearHighlights() {
        // Reset user circles
        for (Circle c : userCircles.values()) {
            c.setFill(Color.LIGHTBLUE);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
        }
        // Reset post circles
        for (Circle c : postCircles.values()) {
            c.setFill(Color.LIGHTYELLOW);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
        }
    }

    // ----- Helper coordinates (same as before) -----
    private int getPostX(String post) {
        if (post.equals("Food Post")) return 60;
        else if (post.equals("Sports Post")) return 400;
        else return 740;
    }

    private int getPostY(String post) {
        if (post.equals("Food Post")) return 360;
        else if (post.equals("Sports Post")) return 60;
        else return 280;
    }
}