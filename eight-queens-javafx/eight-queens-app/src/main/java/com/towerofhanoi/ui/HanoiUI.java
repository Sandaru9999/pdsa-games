package com.towerofhanoi.ui;

import com.eightqueens.ui.MenuScreen;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class HanoiUI {

    private Stage stage;
    private VBox root;
    private TextField diskInput;
    private ChoiceBox<Integer> pegChoice;
    private TextField playerNameInput;
    private HBox pegBoxes;
    private List<Stack<Rectangle>> pegStacks = new ArrayList<>();
    private List<VBox> pegVBoxes = new ArrayList<>();
    private Rectangle selectedDisk;
    private int numDisks;
    private int movesCount = 0;

    public HanoiUI(Stage stage) {
        this.stage = stage;
        root = new VBox(20);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1e3c72, #2a5298);");

        // Title
        javafx.scene.control.Label title = new javafx.scene.control.Label("Tower of Hanoi");
        title.setFont(Font.font("Arial", 32));
        title.setTextFill(Color.WHITE);

        // Player input
        playerNameInput = new TextField();
        playerNameInput.setPromptText("Enter Player Name");
        playerNameInput.setMaxWidth(200);

        diskInput = new TextField();
        diskInput.setPromptText("Number of disks (5-10)");
        diskInput.setMaxWidth(120);

        pegChoice = new ChoiceBox<>();
        pegChoice.getItems().addAll(3, 4);
        pegChoice.setValue(3);

        Button randomBtn = createModernButton("Random Setup");
        randomBtn.setOnAction(e -> randomizeGame());

        Button backBtn = createModernButton("Back to Menu");
        backBtn.setOnAction(e -> MenuScreen.open(stage));

        HBox controls = new HBox(15, playerNameInput, diskInput, pegChoice, randomBtn, backBtn);
        controls.setAlignment(Pos.CENTER);

        // Peg visual area
        pegBoxes = new HBox(40);
        pegBoxes.setAlignment(Pos.BOTTOM_CENTER);
        pegBoxes.setPrefHeight(300);

        root.getChildren().addAll(title, controls, pegBoxes);

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);
        stage.setTitle("Tower of Hanoi");
        stage.show();
    }

    private void randomizeGame() {
        Random rand = new Random();
        numDisks = rand.nextInt(6) + 5; // 5–10 disks
        diskInput.setText(String.valueOf(numDisks));
        pegChoice.setValue(rand.nextInt(2) + 3); // 3 or 4 pegs
        setupGame(numDisks, pegChoice.getValue());
    }

    private void setupGame(int disks, int numPegs) {
        pegBoxes.getChildren().clear();
        pegStacks.clear();
        pegVBoxes.clear();
        selectedDisk = null;
        movesCount = 0;

        Color[] colors = {Color.web("#FF6B6B"), Color.web("#4ECDC4"), Color.web("#FFD93D"),
                Color.web("#1A535C"), Color.web("#FF6B6B"), Color.web("#6A0572"), Color.web("#FF9F1C")};

        for (int i = 0; i < numPegs; i++) {
            VBox pegVBox = new VBox(4);
            pegVBox.setAlignment(Pos.BOTTOM_CENTER);
            pegVBox.setPrefSize(120, 250);
            pegVBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 10;");
            pegVBox.setEffect(new DropShadow(8, Color.BLACK));

            Stack<Rectangle> stack = new Stack<>();
            pegStacks.add(stack);
            pegVBoxes.add(pegVBox);

            if (i == 0) {
                for (int d = disks; d >= 1; d--) {
                    Rectangle disk = new Rectangle(d * 20, 25, colors[d % colors.length]);
                    disk.setArcWidth(15);
                    disk.setArcHeight(15);
                    disk.setOnMouseClicked(ev -> selectDisk(disk));
                    stack.push(disk);
                    pegVBox.getChildren().add(disk);
                }
            }

            final int index = i;
            pegVBox.setOnMouseClicked(ev -> moveDisk(index));

            pegBoxes.getChildren().add(pegVBox);
        }
    }

    private void selectDisk(Rectangle disk) {
        // Only allow selecting top disk of its peg
        for (int i = 0; i < pegStacks.size(); i++) {
            Stack<Rectangle> stack = pegStacks.get(i);
            if (!stack.isEmpty() && stack.peek() == disk) {
                if (selectedDisk != null) selectedDisk.setStroke(null);
                selectedDisk = disk;
                selectedDisk.setStroke(Color.GOLD);
                selectedDisk.setStrokeWidth(3);
                break;
            }
        }
    }

    private void moveDisk(int targetPegIndex) {
        if (selectedDisk == null) return;

        int sourcePegIndex = -1;
        for (int i = 0; i < pegStacks.size(); i++) {
            if (!pegStacks.get(i).isEmpty() && pegStacks.get(i).peek() == selectedDisk) {
                sourcePegIndex = i;
                break;
            }
        }
        if (sourcePegIndex == -1) return;

        Stack<Rectangle> targetStack = pegStacks.get(targetPegIndex);
        if (!targetStack.isEmpty() && targetStack.peek().getWidth() < selectedDisk.getWidth()) {
            showAlert("Cannot place larger disk on smaller disk!");
            return;
        }

        // Move disk
        pegStacks.get(sourcePegIndex).pop();
        pegVBoxes.get(sourcePegIndex).getChildren().remove(selectedDisk);

        targetStack.push(selectedDisk);
        pegVBoxes.get(targetPegIndex).getChildren().add(selectedDisk);

        selectedDisk.setStroke(null);
        selectedDisk = null;
        movesCount++;

        checkWin();
    }

    private void checkWin() {
        Stack<Rectangle> lastPeg = pegStacks.get(pegStacks.size() - 1);
        if (lastPeg.size() == numDisks) {
            showAlert("Congratulations! You solved in " + movesCount + " moves!");
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Tower of Hanoi");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private Button createModernButton(String text) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Verdana", 16));
        btn.setTextFill(Color.WHITE);
        btn.setPrefWidth(180);
        btn.setPrefHeight(40);
        btn.setStyle("-fx-background-radius: 20; -fx-background-color: linear-gradient(to right, #FF416C, #FF4B2B);");
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0,0,0,0.3));
        shadow.setRadius(8);
        btn.setEffect(shadow);

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-radius: 20; -fx-background-color: linear-gradient(to right, #FF4B2B, #FF416C);"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-radius: 20; -fx-background-color: linear-gradient(to right, #FF416C, #FF4B2B);"));
        return btn;
    }

    public static void open(Stage stage) {
        new HanoiUI(stage);
    }
}
