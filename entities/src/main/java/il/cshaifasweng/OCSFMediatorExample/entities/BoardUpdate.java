package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Server -> both players: the board as it is now.
 * The same message goes to the two players after every move.
 */
public class BoardUpdate implements Serializable {

	private static final long serialVersionUID = 1L;

	private char[][] board;      // 3x3, each cell is 'X', 'O' or ' ' (empty)
	private char turn;           // the symbol that plays next
	private GameStatus status;

	public BoardUpdate(char[][] board, char turn, GameStatus status) {
		this.board = board;
		this.turn = turn;
		this.status = status;
	}

	public char[][] getBoard() {
		return board;
	}

	public char getTurn() {
		return turn;
	}

	public GameStatus getStatus() {
		return status;
	}
}
