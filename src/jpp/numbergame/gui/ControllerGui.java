package jpp.numbergame.gui;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import jpp.numbergame.Direction;
import jpp.numbergame.NumberGame;
import jpp.numbergame.Tile;


import java.io.*;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;


public class ControllerGui implements Initializable {

    Stage primaryStage = NumberGui.getPrimaryStage();
    @FXML private AnchorPane anchorPane = new AnchorPane();
    @FXML private Label result = new Label();
    @FXML private GridPane gridPane = new GridPane();
    AnchorPane endPane = new AnchorPane();
    NumberGame game = new NumberGame(4,4);
    Tile[][] tileField = game.field;

    List<Label> finalScoresNames = new ArrayList<>();
    List<Label> finalScores = new ArrayList<>();
    Label outOfMoves = new Label("Out of moves!");
    Label score = new Label("Score");
    Label resultLabel = new Label();
    TextField name = new TextField();
    Button submit = new Button("Submit");
    Button startNewGame = new Button("Start new Game");
    Label error = new Label("Enter a name first!");

    public void updatePoints(NumberGame exampleGame){
        result.setText(String.valueOf(exampleGame.getPoints()));
    }

    public void createExampleGame(){
        game = new NumberGame(4,4);
        game.addTile(3,0 , 2);
        game.addTile(0,0 , 2);
        game.addTile(3,2 , 4);
        game.addTile(3,3 , 2);
        game.addTile(2,3 , 2);
        game.addTile(0,2,2);
        game.addTile(0,3,4);
        showField();
    }

    private void showField() {
        gridPane.getChildren().remove(0, gridPane.getChildren().size()-1);
        tileField = game.field;
        for(int i = 0; i< tileField.length; i++){
            for(int j = 0; j< tileField[0].length; j++){
                if(tileField[i][j] != null) {
                    tileField[i][j].setStroke(Paint.valueOf("black"));

                    // text
                    Text value = new Text(String.valueOf(tileField[i][j].getValue()));
                    value.setFill(Paint.valueOf("white"));
                    DropShadow shadow = new DropShadow();
                    shadow.setColor(Color.GRAY);
                    value.setEffect(shadow);

                    double size = gridPane.getHeight();

                    value.setFont(new Font(size/6));

                    if(tileField[i][j].getValue() == 2){
                        tileField[i][j].setFill(Paint.valueOf("lightgreen"));
                    }
                    else if(tileField[i][j].getValue() == 4){
                        tileField[i][j].setFill(Color.GREEN);
                    }
                    else if(tileField[i][j].getValue() == 8){
                        tileField[i][j].setFill(Color.GREEN.darker());
                    }
                    else if (tileField[i][j].getValue() == 16){
                        tileField[i][j].setFill(Color.GREEN.darker().darker());
                    }
                    else if(tileField[i][j].getValue() == 32){
                        tileField[i][j].setFill(Color.GREEN.darker().darker().darker());
                    }
                    else if(tileField[i][j].getValue() == 64) {
                        tileField[i][j].setFill(Paint.valueOf("lightblue"));
                    }
                    else if(tileField[i][j].getValue() == 128){
                        value.setFont(new Font(gridPane.getHeight()*2.0/15.0));
                        tileField[i][j].setFill(Color.BLUE);
                    }
                    else if(tileField[i][j].getValue() == 256){
                        value.setFont(new Font(gridPane.getHeight()*2.0/15.0));
                        tileField[i][j].setFill(Color.BLUE.darker());
                    }
                    else if(tileField[i][j].getValue() == 512){
                        value.setFont(new Font(gridPane.getHeight()*2.0/15.0));
                        tileField[i][j].setFill(Color.BLUE.darker().darker());
                    }
                    else if(tileField[i][j].getValue() == 1024){
                        value.setFont(new Font(gridPane.getHeight()/10));
                        tileField[i][j].setFill(Color.BLUE.darker().darker().darker());
                    }
                    else if(tileField[i][j].getValue() == 2048){
                        value.setFont(new Font(gridPane.getHeight()/10.0));
                        tileField[i][j].setFill(Color.PURPLE);
                    }
                    tileField[i][j].setHeight(gridPane.getHeight()/4.0);
                    tileField[i][j].setWidth(gridPane.getWidth()/4.0);

                    StackPane stackPane = new StackPane();
                    stackPane.getChildren().addAll(tileField[i][j], value);
                    gridPane.add(stackPane, j,i);
                }
                else {
                    Rectangle rec = new Rectangle(gridPane.getHeight()/4.0,gridPane.getHeight()/4.0);
                    rec.setStroke(Paint.valueOf("white"));
                    rec.setFill(Paint.valueOf("D3D3D3"));
                    gridPane.add(rec,j,i);
                }
            }
        }
    }

    public void createRandomGame(){
        game = new NumberGame(4,4, 1);
        showField();
    }

    public Map<String, Integer> sortHighestScores(){

        // read the data from file
        Path filePath = Paths.get("src/jpp/numbergame/gui/scores.txt");
        String absolutePath = filePath.toAbsolutePath().toString();
        File file = new File(absolutePath);
        Map<String, Integer> highestScoresFile = new HashMap<>();
        try {
            FileReader reader = new FileReader(file);
            StringBuilder str = new StringBuilder();
            int content;
            while ((content = reader.read()) != -1) {
                str.append((char) content);
            }
            reader.close();

            //add to the map
            StringBuilder line = new StringBuilder();
            for(char c : str.toString().toCharArray()){
                line.append(c);
                if( c == '\n'){
                    int i = 0;
                    for(char l : line.toString().toCharArray()){
                        i++;
                        if(l == ':'){       // the space
                            String name = line.substring(0,i -1);
                            String score = line.substring(i, line.length()-1);
                            int scoreInt = Integer.parseInt(score);
                            highestScoresFile.put(name, scoreInt);
                            break;
                        }
                    }
                    line = new StringBuilder();     // empty
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("file not found");
        } catch (IOException e) {
            System.out.println("the writer is mot defined or can't read");
        }
        for(String nm : highestScoresFile.keySet()){
            System.out.println("name:" + nm);
            System.out.println("score:" + highestScoresFile.get(nm));
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(highestScoresFile.entrySet());
        list.sort(Map.Entry.comparingByValue());

        Map<String, Integer> result = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : list) {
            System.out.println("result:" + entry.getKey() + entry.getValue());
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public void showScoreLabels (){

        Map<String, Integer> scores = sortHighestScores();
        List<String> keys = scores.keySet().stream().toList();
        if(keys.size() <=5){
            // show all
            for(int i=keys.size()-1; i>=0; i--){
                Label nm = new Label(keys.get(i));
                nm.setFont(new Font(20));
                nm.setTextFill(Paint.valueOf("white"));
                finalScoresNames.add(nm);
                Label score = new Label(String.valueOf(scores.get(keys.get(i))));
                score.setFont(new Font(20));
                score.setTextFill(Paint.valueOf("white"));
                finalScores.add(score);
            }
        }
        else {
            for(int i=keys.size()-1; i>=keys.size()-5; i--){
                Label nm = new Label(keys.get(i));
                nm.setFont(new Font(20));
                nm.setTextFill(Paint.valueOf("white"));
                finalScoresNames.add(nm);
                Label score = new Label(String.valueOf(scores.get(keys.get(i))));
                score.setFont(new Font(20));
                score.setTextFill(Paint.valueOf("white"));
                finalScores.add(score);
            }
        }

        // style and place the Labels
        for (Label nm : finalScoresNames){
            nm.setLayoutX(primaryStage.getWidth()/8);
            finalScores.get(finalScoresNames.indexOf(nm)).setLayoutX(primaryStage.getWidth()/2);
            if(finalScoresNames.indexOf(nm) == 0){
                nm.setLayoutY(primaryStage.getHeight()/2 + 40);
                finalScores.get(0).setLayoutY(primaryStage.getHeight()/2 + 40);
            }
            else{
                Label previousName = finalScoresNames.get(finalScoresNames.indexOf(nm)-1);
                Label previousScore = finalScores.get(finalScoresNames.indexOf(nm) -1);
                nm.setLayoutY(previousName.getLayoutY() + 30);
                finalScores.get(finalScoresNames.indexOf(nm)).setLayoutY(previousScore.getLayoutY() + 30);
            }
            if(!endPane.getChildren().contains(nm) && !endPane.getChildren().contains(finalScores.get(finalScoresNames.indexOf(nm)))) {
                endPane.getChildren().add(nm);
                endPane.getChildren().add(finalScores.get(finalScoresNames.indexOf(nm)));
            }
        }

    }

    public void showEndPane(){
        endPane.setPrefHeight(anchorPane.getHeight());
        endPane.setPrefWidth(anchorPane.getWidth());
        endPane.setLayoutX(anchorPane.getLayoutX());
        endPane.setLayoutY(anchorPane.getLayoutY());
        Color greyblue = Color.rgb(9,60,95,0.9);


        Background bg = new Background(new BackgroundFill(greyblue, CornerRadii.EMPTY, Insets.EMPTY ));
        endPane.setBackground(bg);
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.GRAY);
        //endPane.setOpacity(0.5);

        // out of moves label

        outOfMoves.setTextFill(Paint.valueOf("darkorange"));
        outOfMoves.setFont(new Font(40));
        outOfMoves.setStyle("-fx-font-weight: bold");
        outOfMoves.setLayoutX(primaryStage.getWidth()/4);
        outOfMoves.setLayoutY(primaryStage.getHeight()/10);
        outOfMoves.setEffect(shadow);

        // score label

        score.setPrefWidth(80);
        score.setTextFill(Paint.valueOf("darkblue"));
        score.setStyle("-fx-font-weight: bold");
        score.setEffect(shadow);
        score.setFont(new Font(25));
        score.setLayoutX(primaryStage.getWidth()/3);
        score.setLayoutY(primaryStage.getHeight()/5);

        // result label

        resultLabel.setText(this.result.getText());
        resultLabel.setTextFill(Paint.valueOf("darkblue"));
        resultLabel.setStyle("-fx-font-weight: bold");
        resultLabel.setEffect(shadow);
        resultLabel.setFont(new Font(25));
        resultLabel.setLayoutX(score.getLayoutX() + score.getPrefWidth() + 40);
        resultLabel.setLayoutY(score.getLayoutY());

        // input

        name.setPrefWidth(150);
        name.setPromptText("Enter your name!");
        name.setLayoutX(primaryStage.getWidth()/8);
        name.setLayoutY(primaryStage.getHeight()/2);



        // buttons


        startNewGame.setPrefWidth(150);
        submit.setPrefWidth(100);
        submit.setLayoutX(name.getLayoutX() + name.getPrefWidth() + 10);
        submit.setLayoutY(name.getLayoutY());
        startNewGame.setLayoutX(submit.getLayoutX() + submit.getPrefWidth() + 10);
        startNewGame.setLayoutY(submit.getLayoutY());

        // read the name after pressing submit
        error.setLayoutX(submit.getLayoutX());
        error.setLayoutY(submit.getLayoutY() - 40);
        error.setTextFill(Paint.valueOf("red"));


        // save the input name
        name.setOnKeyPressed(event -> {
            if(event.getCode() == KeyCode.ENTER){
                endPane.getChildren().remove(error);
            }
            endPane.getChildren().remove(error);
        });
        submit.setOnMouseClicked(event -> {
            List<String> names = new ArrayList<>();
            for(Label nm: finalScoresNames){
                names.add(nm.getText());
            }
            int numOfSpaces =  name.getText().length() -  name.getText().replaceAll(" ", "").length();
            if( numOfSpaces == name.getText().length() || name.getText().isEmpty() || Objects.equals(name.getText(), " ") || name.getText() == null ){
                if(!endPane.getChildren().contains(error)) {
                    endPane.getChildren().add(error);
                }
            }
            else if(names.contains(name.getText())){
                error.setText("The name already exist. Try another one.");
                if(!endPane.getChildren().contains(error)) {
                    endPane.getChildren().add(error);
                }
            }
            else{
                submit.setDisable(true);
                name.setDisable(true);
                startNewGame.setDisable(false);
                // save extern
                try {
                    Path filePath = Paths.get("src/jpp/numbergame/gui/scores.txt");
                    String absolutePath = filePath.toAbsolutePath().toString();
                    File file = new File(absolutePath);
                    FileReader reader = new FileReader(file);
                    StringBuilder str = new StringBuilder();
                    int content;
                    while ((content = reader.read()) != -1) {
                        str.append((char) content);
                    }
                    FileWriter writer = new FileWriter(file);
                    writer.write( str + name.getText()+ ":" + game.getPoints() + "\n");
                    writer.close();
                } catch (FileNotFoundException e) {
                    System.out.println("file not found");
                } catch (IOException e) {
                    System.out.println("writer not defined");
                }
                // empty the lists
                for(Label nm: finalScoresNames){
                    endPane.getChildren().remove(nm);
                    endPane.getChildren().remove(finalScores.get(finalScoresNames.indexOf(nm)));
                }
                finalScoresNames = new ArrayList<>();
                finalScores = new ArrayList<>();

                showScoreLabels();
            }

        });

        startNewGame.setDisable(true);

        startNewGame.setOnMouseClicked(event -> {
            if(submit.isDisabled()) {
                anchorPane.getChildren().remove(endPane);
                reset();
            }
            else {
                error.setText("Submit the name please!");
                endPane.getChildren().add(error);
            }
        });

        endPane.getChildren().add(outOfMoves);
        endPane.getChildren().add(score);
        endPane.getChildren().add(name);
        endPane.getChildren().add(submit);
        endPane.getChildren().add(startNewGame);
        endPane.getChildren().add(resultLabel);
        if(!anchorPane.getChildren().contains(endPane)) {
            anchorPane.getChildren().add(endPane);
        }

        showScoreLabels();
    }

    public void reset(){

        primaryStage.close();
        Platform.runLater( () -> {
            try {
                new NumberGui().start( primaryStage );
            } catch (Exception e) {
               //
            }
        });

        startNewGame();
    }

    public void startNewGame(){
        createRandomGame();
        // key events handle move keys
        anchorPane.setOnKeyPressed(event -> {
            if(game.canMove()) {
                if (event.getCode() == KeyCode.UP) {
                    System.out.println("pressed up");
                    if (game.canMove(Direction.UP)) {
                        game.move(Direction.UP);
                        game.addRandomTile();
                        updatePoints(game);
                        showField();
                    }
                } else if (event.getCode() == KeyCode.DOWN) {
                    System.out.println("pressed down");
                    if (game.canMove(Direction.DOWN)) {
                        game.move(Direction.DOWN);
                        game.addRandomTile();
                        updatePoints(game);
                        showField();
                    }
                } else if (event.getCode() == KeyCode.RIGHT) {
                    System.out.println("pressed right");
                    if (game.canMove(Direction.RIGHT)) {
                        game.move(Direction.RIGHT);
                        game.addRandomTile();
                        updatePoints(game);
                        showField();
                    }
                } else if (event.getCode() == KeyCode.LEFT) {
                    System.out.println("pressed left");
                    if (game.canMove(Direction.LEFT)) {
                        game.move(Direction.LEFT);
                        game.addRandomTile();
                        updatePoints(game);
                        showField();
                    }
                }
            }
            else {
                // game over, show results
                showEndPane();
            }
        });
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gridPane.setMinWidth(300);
        gridPane.setMinHeight(300);



        startNewGame();
        updatePoints(game);

        //make the windows resizable
        ChangeListener<Number> stageSizeListener =  (observable, oldValue, newValue) -> {
            gridPane.getChildren().remove(0, gridPane.getChildren().size()-1);
            showField();
            System.out.println("grid width: " + gridPane.getWidth());
            System.out.println("grid height: " + gridPane.getHeight());

            double newWidth = primaryStage.getWidth()-30;
            double newHeight = primaryStage.getHeight()-100;
            if(newHeight>newWidth){
                newHeight = newWidth;
            }
            else if(newHeight<newWidth){
                newWidth = newHeight;
            }
            gridPane.setPrefHeight(newHeight);
            gridPane.setPrefWidth(newWidth);

            outOfMoves.setLayoutX(primaryStage.getWidth()/4);
            outOfMoves.setLayoutY(primaryStage.getHeight()/10);
            score.setLayoutX(primaryStage.getWidth()/3);
            score.setLayoutY(primaryStage.getHeight()/5);
            resultLabel.setLayoutX(score.getLayoutX() + score.getPrefWidth() + 40);
            resultLabel.setLayoutY(score.getLayoutY());
            name.setLayoutX(primaryStage.getWidth()/8);
            name.setLayoutY(primaryStage.getHeight()/2);
            submit.setLayoutX(name.getLayoutX() + name.getPrefWidth() + 10);
            submit.setLayoutY(name.getLayoutY());
            startNewGame.setLayoutX(submit.getLayoutX() + submit.getPrefWidth() + 10);
            startNewGame.setLayoutY(submit.getLayoutY());
            error.setLayoutX(submit.getLayoutX());
            error.setLayoutY(submit.getLayoutY() - 40);
        };
        primaryStage.widthProperty().addListener(stageSizeListener);
        primaryStage.heightProperty().addListener(stageSizeListener);

    }



}
