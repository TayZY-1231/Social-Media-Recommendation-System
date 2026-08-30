package socialmedia;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;

import java.util.*;

public class SocialGraphView extends Pane {

    private Graph<? extends Displayable> graph;
    private Map<String, Set<String>> likedPosts; // user -> set of posts
    private Map<String, Circle> userCircles = new HashMap<>();
    private Map<String, Circle> postCircles = new HashMap<>();

    // Fixed coordinates for all post types
    public static final Map<String, int[]> POST_COORDS = new HashMap<>();
    static {
        POST_COORDS.put("Food Post", new int[]{60, 310});
        POST_COORDS.put("Sports Post", new int[]{400, 60});
        POST_COORDS.put("Technology Post", new int[]{780, 260});
        POST_COORDS.put("Memes Post", new int[]{1000, 480});     
        POST_COORDS.put("News Post", new int[]{500, 750});    
        POST_COORDS.put("DIY Post", new int[]{100, 600});
    }

    public SocialGraphView(Graph<? extends Displayable> graph,
                           Map<String, Set<String>> likedPosts) {
        this.graph = graph;
        this.likedPosts = likedPosts;
        drawGraph();
    }

    public void updateGraph(Graph<? extends Displayable> newGraph,
                            Map<String, Set<String>> newLikes) {
        this.graph = newGraph;
        this.likedPosts = newLikes;
        drawGraph();
    }

    private void drawGraph() {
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
                if (i < v) {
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
            Set<String> posts = likedPosts.get(person);
            if (posts != null) {
                int x1 = graph.getVertex(i).getX();
                int y1 = graph.getVertex(i).getY();
                for (String post : posts) {
                    if (POST_COORDS.containsKey(post)) {
                        int[] coords = POST_COORDS.get(post);
                        int x2 = coords[0];
                        int y2 = coords[1];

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
            circle.setUserData(name);

            Text text = new Text(x - 18, y + 5, name);
            getChildren().addAll(circle, text);

            userCircles.put(name, circle);
        }
    }

    private void drawPosts() {
        for (String post : POST_COORDS.keySet()) {
            int[] coords = POST_COORDS.get(post);
            int x = coords[0];
            int y = coords[1];

            Circle circle = new Circle(x, y, 42);
            circle.setFill(Color.LIGHTYELLOW);
            circle.setStroke(Color.BLACK);
            circle.setUserData(post);

            Text text;
            if (post.equals("Technology Post")) {
                text = new Text(x - 32, y, "Technology");
                Text text2 = new Text(x - 12, y + 15, "Post");
                getChildren().addAll(circle, text, text2);
            } else if (post.equals("Memes Post")) {
                text = new Text(x - 25, y - 5, "Memes");
                Text text2 = new Text(x - 15, y + 15, "Post");
                getChildren().addAll(circle, text, text2);
            } else if (post.equals("DIY Post")) {
                text = new Text(x - 25, y, "DIY");
                Text text2 = new Text(x - 15, y + 15, "Post");
                getChildren().addAll(circle, text, text2);
            } else if (post.equals("News Post")) {
                text = new Text(x - 25, y, "News");
                Text text2 = new Text(x - 15, y + 15, "Post");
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
        clearHighlights();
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
        for (Circle c : userCircles.values()) {
            c.setFill(Color.LIGHTBLUE);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
        }
        for (Circle c : postCircles.values()) {
            c.setFill(Color.LIGHTYELLOW);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(1);
        }
    }
}
