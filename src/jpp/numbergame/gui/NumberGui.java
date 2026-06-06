package jpp.numbergame.gui;

import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

// manifest
// Main-Class: jpp.numbergame.NumberGame.java

public class NumberGui extends Application{
    private static Stage primaryStage;
    public static Scene scene;
    public static Stage getPrimaryStage(){
        System.out.println("get Primary stage");
        return primaryStage;
    }
    public static void main(String[] args) {
        Application.launch(NumberGui.class, args);

    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        NumberGui.primaryStage = primaryStage;
        ChangeListener<Number> stageSizeListener = (observable, oldValue, newValue) ->
                System.out.println("Height: " + primaryStage.getHeight() + " Width: " + primaryStage.getWidth());

        primaryStage.widthProperty().addListener(stageSizeListener);
        primaryStage.heightProperty().addListener(stageSizeListener);


        mainWindow();
    }


    public void mainWindow() throws IOException {
        primaryStage.setWidth(630);
        primaryStage.setHeight(700);
        primaryStage.setMinHeight(400.00);
        primaryStage.setMinWidth(500.00);

        // set stage
        Path current = Paths.get("src/jpp/numbergame/gui/gui_version2.fxml");
        String absolutePath = current.toAbsolutePath().toString();
        File file = new File(absolutePath);
        URL url = file.toURI().toURL();
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(url);
        //loader.setRoot(new AnchorPane());
        Scene scene = new Scene(loader.load());
        NumberGui.scene = scene;
        primaryStage.setScene(scene);


        // set icon
        Path currentPathIcon = Paths.get("src/jpp/numbergame/gui/logo2.png");
        String absolutePathIcon = currentPathIcon.toAbsolutePath().toString();
        File fileIcon = new File(absolutePathIcon);
        System.out.println(fileIcon);
        Image icon = new Image(fileIcon.toURI().toURL().toExternalForm());
        primaryStage.getIcons().add(icon);
        primaryStage.show();
        scene.getRoot().requestFocus();

    }
}
