package org.CourseWork;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/CourseWork/MainWindow.fxml")
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1200, 600);
        stage.setScene(scene);
        stage.setTitle("CourseWork");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
