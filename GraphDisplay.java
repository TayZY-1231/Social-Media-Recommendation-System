package socialmedia;

import java.util.Map;
import java.util.Set;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GraphDisplay extends Application {

    private static Graph<user> graph;
    private static Map<String, Set<String>> likedPosts;
    private static boolean toolkitInitialized = false;

    public static void showGraph(Graph<user> g, Map<String, Set<String>> likes) {
        graph = g;
        likedPosts = likes;

        if (!toolkitInitialized) {
            toolkitInitialized = true;
            launch();
        } else {
            Platform.runLater(() -> createNewWindow());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        createNewWindow();
        primaryStage.close();
    }

    private static void createNewWindow() {
        Stage stage = new Stage();
        SocialGraphView graphView = new SocialGraphView(graph, likedPosts);
        Scene scene = new Scene(graphView, 1000, 800);
        stage.setTitle("Social Graph Model");
        stage.setScene(scene);
        stage.show();
    }
}