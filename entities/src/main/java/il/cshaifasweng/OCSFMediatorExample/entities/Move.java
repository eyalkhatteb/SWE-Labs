package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Client -> server: the cell that the player clicked.
 * The client only asks. The server decides if the move is allowed.
 */
public class Move implements Serializable {

	private static final long serialVersionUID = 1L;

	private int row;   // 0, 1 or 2
	private int col;   // 0, 1 or 2

	public Move(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}
}
