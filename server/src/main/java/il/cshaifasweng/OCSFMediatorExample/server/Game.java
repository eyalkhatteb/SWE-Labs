package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Random;

import il.cshaifasweng.OCSFMediatorExample.entities.BoardUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStatus;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

/**
 * One tic-tac-toe game between two connected clients.
 * The whole state of the game is kept here, on the server:
 * who is X, who is O, the board, whose turn it is and the status.
 */
public class Game {

	private static final Random random = new Random();

	private ConnectionToClient playerX;
	private ConnectionToClient playerO;
	private char[][] board;
	private char turn;            // 'X' or 'O': the symbol that plays next
	private GameStatus status;

	public Game(ConnectionToClient first, ConnectionToClient second) {
		start(first, second);
	}

	/**
	 * Starts a round with an empty board.
	 * Who gets X and who plays first are two separate random choices.
	 */
	private void start(ConnectionToClient first, ConnectionToClient second) {
		if (random.nextBoolean()) {
			playerX = first;
			playerO = second;
		} else {
			playerX = second;
			playerO = first;
		}
		turn = random.nextBoolean() ? 'X' : 'O';

		board = new char[3][3];
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				board[row][col] = ' ';
			}
		}
		status = GameStatus.PLAYING;
	}

	/** A new round for the same two players. */
	public void restart() {
		start(playerX, playerO);
	}

	/** One of the players disconnected, so the game ends. */
	public void playerLeft() {
		status = GameStatus.OPPONENT_LEFT;
	}

	/**
	 * Tries to put the symbol in the cell.
	 * Returns null if the move was made, or a short text that says why it is not allowed.
	 */
	public String play(char symbol, int row, int col) {
		if (status != GameStatus.PLAYING) {
			return "The game is over.";
		}
		if (symbol != turn) {
			return "It is not your turn.";
		}
		if (row < 0 || row > 2 || col < 0 || col > 2) {
			return "There is no such cell.";
		}
		if (board[row][col] != ' ') {
			return "This cell is already taken.";
		}

		board[row][col] = symbol;
		if (hasWon(symbol)) {
			status = (symbol == 'X') ? GameStatus.X_WON : GameStatus.O_WON;
		} else if (isFull()) {
			status = GameStatus.DRAW;
		} else {
			turn = (turn == 'X') ? 'O' : 'X';
		}
		return null;
	}

	/** True if the symbol fills a whole row, a whole column or a diagonal. */
	private boolean hasWon(char s) {
		for (int i = 0; i < 3; i++) {
			if (board[i][0] == s && board[i][1] == s && board[i][2] == s) {
				return true;
			}
			if (board[0][i] == s && board[1][i] == s && board[2][i] == s) {
				return true;
			}
		}
		if (board[0][0] == s && board[1][1] == s && board[2][2] == s) {
			return true;
		}
		return board[0][2] == s && board[1][1] == s && board[2][0] == s;
	}

	private boolean isFull() {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 3; col++) {
				if (board[row][col] == ' ') {
					return false;
				}
			}
		}
		return true;
	}

	/** The message that describes the board now. It holds a copy of the board. */
	public BoardUpdate getBoardUpdate() {
		char[][] copy = new char[3][3];
		for (int row = 0; row < 3; row++) {
			copy[row] = board[row].clone();
		}
		return new BoardUpdate(copy, turn, status);
	}

	public char symbolOf(ConnectionToClient client) {
		return (client == playerX) ? 'X' : 'O';
	}

	public ConnectionToClient getOtherPlayer(ConnectionToClient client) {
		return (client == playerX) ? playerO : playerX;
	}

	public ConnectionToClient getPlayerX() {
		return playerX;
	}

	public ConnectionToClient getPlayerO() {
		return playerO;
	}

	public char getTurn() {
		return turn;
	}

	public GameStatus getStatus() {
		return status;
	}
}
