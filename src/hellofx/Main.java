package hellofx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        UIManager uiManager = new UIManager();
        Scene scene = new Scene(uiManager.getRoot(), 1200, 730);
        primaryStage.setTitle("UrbanFlow: Smart City Traffic Simulation");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}