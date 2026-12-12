package il.cshaifasweng.OCSFMediatorExample.client;

import java.io.IOException;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import il.cshaifasweng.OCSFMediatorExample.entities.BoardUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStatus;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * The game screen. It only shows what the server sends and sends the player's clicks to the server.
 * The rules of the game are not here: they are on the server.
 */
public class GameController {

    private static final String CELL_STYLE = "-fx-font-size: 40; -fx-font-weight: bold; -fx-opacity: 1; ";

    @FXML
    private Label symbolLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private GridPane boardGrid;

    @FXML
    private Button newGameButton;

    private Button[][] cells = new Button[3][3];

    // 'X' or 'O'. The server chooses it. It is read and written only on the JavaFX thread.
    private char mySymbol = ' ';

    @FXML
    void initialize() {
        // build the board: one button for each of the 9 cells
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                final int r = row;
                final int c = col;
                Button cell = new Button();
                cell.setPrefSize(100, 100);
                cell.setStyle(CELL_STYLE);
                cell.setDisable(true);
                cell.setOnAction(event -> cellClicked(r, c));
                cells[row][col] = cell;
                boardGrid.add(cell, col, row);
            }
        }

        // First subscribe, and only then ask the server to join a game.
        // In the other order an answer that comes very fast could be missed.
        EventBus.getDefault().register(this);
        try {
            SimpleClient.getClient().sendToServer("add client");
        } catch (IOException e) {
            statusLabel.setText("Could not reach the server.");
        }
    }

    /** The player clicked an empty cell on his turn: ask the server to make the move. */
    private void cellClicked(int row, int col) {
        // no second click until the server answers
        setBoardDisabled();
        try {
            SimpleClient.getClient().sendToServer(new Move(row, col));
        } catch (IOException e) {
            statusLabel.setText("Could not send the move to the server.");
        }
    }

    @FXML
    void newGame(ActionEvent event) {
        try {
            SimpleClient.getClient().sendToServer("new game");
        } catch (IOException e) {
            statusLabel.setText("Could not reach the server.");
        }
    }

    // The three methods below are called by the EventBus on the OCSF thread that reads from the server.
    // Only the JavaFX thread may touch the screen, so the work is handed to it with Platform.runLater.

    @Subscribe
    public void onGameStartEvent(GameStartEvent event) {
        Platform.runLater(() -> {
            mySymbol = event.getGameStart().getSymbol();
            symbolLabel.setText("You are " + mySymbol);
        });
    }

    @Subscribe
    public void onBoardUpdateEvent(BoardUpdateEvent event) {
        Platform.runLater(() -> showBoard(event.getBoardUpdate()));
    }

    @Subscribe
    public void onConnectionLostEvent(ConnectionLostEvent event) {
        Platform.runLater(() -> {
            setBoardDisabled();
            newGameButton.setDisable(true);
            statusLabel.setText("The connection to the server was lost.");
        });
    }

    /** Draws the board that the server sent and updates the texts and the buttons. */
    private void showBoard(BoardUpdate update) {
        char[][] board = update.getBoard();
        GameStatus status = update.getStatus();
        boolean myTurn = (status == GameStatus.PLAYING && update.getTurn() == mySymbol);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                char mark = board[row][col];
                Button cell = cells[row][col];
                cell.setText(mark == ' ' ? "" : String.valueOf(mark));
                cell.setStyle(CELL_STYLE + (mark == 'X' ? "-fx-text-fill: #1f5fbf;" : "-fx-text-fill: #c62828;"));
                // a cell can be clicked only on my turn and only when it is empty
                cell.setDisable(!myTurn || mark != ' ');
            }
        }

        // another round can be asked for only after the game ended
        boolean gameEnded = (status == GameStatus.X_WON || status == GameStatus.O_WON || status == GameStatus.DRAW);
        newGameButton.setDisable(!gameEnded);

        if (status == GameStatus.PLAYING) {
            statusLabel.setText(myTurn ? "Your turn" : "The other player's turn");
        } else if (status == GameStatus.DRAW) {
            statusLabel.setText("Draw!");
        } else if (status == GameStatus.OPPONENT_LEFT) {
            mySymbol = ' ';
            symbolLabel.setText("");
            statusLabel.setText("The other player left.\nWaiting for another player...");
        } else {
            boolean iWon = (status == GameStatus.X_WON && mySymbol == 'X')
                    || (status == GameStatus.O_WON && mySymbol == 'O');
            statusLabel.setText(iWon ? "You won!" : "You lost.");
        }
    }

    private void setBoardDisabled() {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                cells[row][col].setDisable(true);
            }
        }
    }
}
