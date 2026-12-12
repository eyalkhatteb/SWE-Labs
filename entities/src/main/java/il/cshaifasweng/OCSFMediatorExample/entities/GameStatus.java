package il.cshaifasweng.OCSFMediatorExample.entities;

/**
 * The state of a game, as the server sees it.
 */
public enum GameStatus {
	PLAYING,        // the game is on
	X_WON,
	O_WON,
	DRAW,           // the board is full and nobody won
	OPPONENT_LEFT   // the other player disconnected
}
