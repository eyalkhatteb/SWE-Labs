package il.cshaifasweng.OCSFMediatorExample.client;

import il.cshaifasweng.OCSFMediatorExample.entities.BoardUpdate;

public class BoardUpdateEvent {
	private BoardUpdate boardUpdate;

	public BoardUpdate getBoardUpdate() {
		return boardUpdate;
	}

	public BoardUpdateEvent(BoardUpdate boardUpdate) {
		this.boardUpdate = boardUpdate;
	}
}
