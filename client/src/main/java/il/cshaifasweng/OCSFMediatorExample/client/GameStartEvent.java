package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;

public class GameStartEvent {
	private GameStart gameStart;

	public GameStart getGameStart() {
		return gameStart;
	}

	public GameStartEvent(GameStart gameStart) {
		this.gameStart = gameStart;
	}
}
