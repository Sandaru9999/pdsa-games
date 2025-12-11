package com.snakeandladder.ui;

import com.eightqueens.ui.MenuScreen;
import com.snakeandladder.db.SnakeLadderDAO;
import com.snakeandladder.logic.SnakeLadderBFS;
import com.snakeandladder.logic.SnakeLadderDP;
import com.snakeandladder.models.SnakeLadderSolution;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;

public class SnakeLadderUI {

    private Stage stage;
    private BorderPane root;
    private GridPane boardGrid;
    private TextArea output;
    private Button rollDiceBtn, backBtn;

    private int N;
    private Map<Integer, Integer> snakes = new HashMap<>();
    private Map<Integer, Integer> ladders = new HashMap<>();
    private Map<Integer, StackPane> cellMap = new HashMap<>();
    private Circle playerCircle;

    private int playerPosition = 1;
    private Random rand = new Random();

    private int correctThrows;

    public SnakeLadderUI(Stage stage) {
        this.stage = stage;
        root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to right, #36d1dc, #5b86e5);");

        output = new TextArea();
        output.setEditable(false);
        output.setPrefHeight(120);

        rollDiceBtn = new Button("Roll Dice");
        rollDiceBtn.setFont(Font.font(16));
        rollDiceBtn.setOnAction(e -> rollDice());

        backBtn = new Button("Back to Menu");
        backBtn.setFont(Font.font(16));
        backBtn.setOnAction(e -> MenuScreen.open(stage));

        HBox topControls = new HBox(20, rollDiceBtn, backBtn);
        topControls.setAlignment(Pos.CENTER);
        topControls.setStyle("-fx-padding: 10px;");

        root.setTop(topControls);
        root.setBottom(output);

        generateBoard();
        drawBoard();

        Scene scene = new Scene(root, 800, 850);
        stage.setScene(scene);
        stage.setTitle("Snake & Ladder");
        stage.show();
    }

    private void generateBoard() {
        N = 8; // default 8x8, can later ask user for 6-12
        int numSnakes = N - 2;
        int numLadders = N - 2;

        snakes.clear();
        ladders.clear();

        while (snakes.size() < numSnakes) {
            int start = 2 + rand.nextInt(N*N - 2);
            int end = 1 + rand.nextInt(start - 1);
            snakes.put(start, end);
        }
        while (ladders.size() < numLadders) {
            int start = 1 + rand.nextInt(N*N - 2);
            int end = start + 1 + rand.nextInt(N*N - start - 1);
            ladders.put(start, end);
        }

        // Calculate correct throws
        SnakeLadderBFS bfsSolver = new SnakeLadderBFS(N, snakes, ladders);
        SnakeLadderDP dpSolver = new SnakeLadderDP(N, snakes, ladders);
        correctThrows = Math.min(bfsSolver.minDiceThrows(), dpSolver.minDiceThrows());

        output.setText("Board generated! Roll dice to move your token.");
    }

    private void drawBoard() {
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setGridLinesVisible(true);

        int num = 1;
        boolean leftToRight = true;

        cellMap.clear();

        for (int r = N-1; r >= 0; r--) {
            for (int c = 0; c < N; c++) {
                int col = leftToRight ? c : (N-1-c);

                StackPane cell = new StackPane();
                cell.setPrefSize(80, 80);
                cell.setStyle("-fx-border-color: black; -fx-background-color: white;");
                Label lbl = new Label(String.valueOf(num));
                lbl.setFont(Font.font(14));
                cell.getChildren().add(lbl);

                boardGrid.add(cell, col, r);
                cellMap.put(num, cell);
                num++;
            }
            leftToRight = !leftToRight;
        }

        // Player marker
        playerCircle = new Circle(20, Color.BLUE);
        StackPane startCell = cellMap.get(1);
        startCell.getChildren().add(playerCircle);

        // Draw snakes
        for (Map.Entry<Integer, Integer> e : snakes.entrySet()) {
            Label snakeLbl = new Label("S↓" + e.getValue());
            snakeLbl.setTextFill(Color.RED);
            snakeLbl.setFont(Font.font(12));
            cellMap.get(e.getKey()).getChildren().add(snakeLbl);
        }

        // Draw ladders
        for (Map.Entry<Integer, Integer> e : ladders.entrySet()) {
            Label ladderLbl = new Label("L↑" + e.getValue());
            ladderLbl.setTextFill(Color.GREEN);
            ladderLbl.setFont(Font.font(12));
            cellMap.get(e.getKey()).getChildren().add(ladderLbl);
        }

        root.setCenter(boardGrid);
    }

    private void rollDice() {
        int dice = 1 + rand.nextInt(6);
        output.appendText("\nDice rolled: " + dice);

        int nextPos = playerPosition + dice;
        if (nextPos > N*N) nextPos = playerPosition;

        if (snakes.containsKey(nextPos)) {
            nextPos = snakes.get(nextPos);
            output.appendText(" => Bitten by snake! Go down to " + nextPos);
        } else if (ladders.containsKey(nextPos)) {
            nextPos = ladders.get(nextPos);
            output.appendText(" => Climbed ladder! Go up to " + nextPos);
        }

        movePlayer(nextPos);
        playerPosition = nextPos;

        if (playerPosition == N*N) {
            output.appendText("\n🎉 You reached the end!");
        }
    }

    private void movePlayer(int nextPos) {
        StackPane oldCell = cellMap.get(playerPosition);
        oldCell.getChildren().remove(playerCircle);

        StackPane newCell = cellMap.get(nextPos);
        newCell.getChildren().add(playerCircle);
    }

    public static void open(Stage stage) {
        new SnakeLadderUI(stage);
    }
}
