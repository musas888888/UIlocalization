package com.example.bmi;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Locale locale = new Locale("en", "US");
        ResourceBundle rb = ResourceBundle.getBundle("com.example.bmi.messages", locale);

        FXMLLoader fxmlLoader = new FXMLLoader(
        Main.class.getResource("/com/example/bmi/bmi-view.fxml"), rb
        );
        
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle(rb.getString("app.title") + " — YOUR NAME HERE");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) { launch(); }
}
