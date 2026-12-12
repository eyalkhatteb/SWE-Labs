package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Server -> one player: a game starts and this is your symbol.
 * It is a personal message: each of the two players gets a different one.
 */
public class GameStart implements Serializable {

	private static final long serialVersionUID = 1L;

	private char symbol;   // 'X' or 'O'

	public GameStart(char symbol) {
		this.symbol = symbol;
	}

	public char getSymbol() {
		return symbol;
	}
}
