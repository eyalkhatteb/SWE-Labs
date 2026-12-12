package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;
import java.util.HashMap;

import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStatus;
import il.cshaifasweng.OCSFMediatorExample.entities.Move;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.AbstractServer;
import il.cshaifasweng.OCSFMediatorExample.server.ocsf.ConnectionToClient;

/**
 * The game server. It pairs the players, keeps the games and checks every move.
 *
 * OCSF runs a separate thread for every client, but it calls handleMessageFromClient
 * through a synchronized method, so only one message is handled at a time.
 * clientConnected and clientDisconnected are synchronized here for the same reason.
 */
public class SimpleServer extends AbstractServer {

	// a client that asked to play and has no opponent yet (null = nobody is waiting)
	private ConnectionToClient waitingClient = null;

	// every client that is in a game -> his game (the two players point to the same Game object)
	private HashMap<ConnectionToClient, Game> games = new HashMap<>();

	// only for the names in the server's printouts
	private int clientCounter = 0;

	public SimpleServer(int port) {
		super(port);
	}

	@Override
	protected void handleMessageFromClient(Object msg, ConnectionToClient client) {
		if (msg instanceof Move) {
			handleMove((Move) msg, client);
			return;
		}
		String msgString = msg.toString();
		if (msgString.startsWith("add client")) {
			addPlayer(client);
		} else if (msgString.startsWith("remove client")) {
			removePlayer(client);
		} else if (msgString.startsWith("new game")) {
			newGame(client);
		}
	}

	/** A client asks to play: he waits, or he is paired with the client that is waiting. */
	private void addPlayer(ConnectionToClient client) {
		if (client == waitingClient || games.containsKey(client)) {
			return;   // he is already in
		}
		if (waitingClient == null) {
			waitingClient = client;
			System.out.println(name(client) + " is waiting for another player");
			return;
		}
		Game game = new Game(waitingClient, client);
		games.put(waitingClient, game);
		games.put(client, game);
		waitingClient = null;
		startRound(game);
	}

	/** Tells the two players that a round starts. */
	private void startRound(Game game) {
		System.out.println("New game: X = " + name(game.getPlayerX()) + ", O = " + name(game.getPlayerO())
				+ ", " + game.getTurn() + " plays first");
		// a personal message to each player: his symbol
		send(game.getPlayerX(), new GameStart('X'));
		send(game.getPlayerO(), new GameStart('O'));
		// the same message to both players: the empty board and who plays first
		sendToBoth(game, game.getBoardUpdate());
	}

	/** A player clicked a cell. The server checks the move, and only then changes the board. */
	private void handleMove(Move move, ConnectionToClient client) {
		Game game = games.get(client);
		if (game == null) {
			return;   // a late click: his game already ended because the other player left
		}
		char symbol = game.symbolOf(client);
		String error = game.play(symbol, move.getRow(), move.getCol());
		if (error != null) {
			// only the player who sent the bad move hears about it
			send(client, new Warning(error));
			send(client, game.getBoardUpdate());
			return;
		}
		System.out.println(symbol + " played row " + (move.getRow() + 1) + ", column " + (move.getCol() + 1));
		if (game.getStatus() == GameStatus.DRAW) {
			System.out.println("Game over: draw");
		} else if (game.getStatus() != GameStatus.PLAYING) {
			System.out.println("Game over: " + symbol + " won");
		}
		sendToBoth(game, game.getBoardUpdate());
	}

	/** After a game ended, one of its players asks for another round. */
	private void newGame(ConnectionToClient client) {
		Game game = games.get(client);
		if (game == null || game.getStatus() == GameStatus.PLAYING) {
			return;
		}
		game.restart();
		startRound(game);
	}

	/** A client left. If he was in a game, the other player is told and waits for a new opponent. */
	private void removePlayer(ConnectionToClient client) {
		if (client == waitingClient) {
			waitingClient = null;
			return;
		}
		Game game = games.remove(client);
		if (game == null) {
			return;   // he was not playing, or he was already removed
		}
		ConnectionToClient other = game.getOtherPlayer(client);
		games.remove(other);
		game.playerLeft();
		send(other, game.getBoardUpdate());
		addPlayer(other);
	}

	private void sendToBoth(Game game, Object msg) {
		send(game.getPlayerX(), msg);
		send(game.getPlayerO(), msg);
	}

	private void send(ConnectionToClient client, Object msg) {
		try {
			client.sendToClient(msg);
		} catch (IOException e) {
			System.out.println("Could not send a message to " + name(client));
		}
	}

	private String name(ConnectionToClient client) {
		return (String) client.getInfo("name");
	}

	// ---- OCSF hooks: called by the framework when a client connects or disconnects ----

	@Override
	protected synchronized void clientConnected(ConnectionToClient client) {
		clientCounter++;
		client.setInfo("name", "Client " + clientCounter + " (" + client.getInetAddress().getHostAddress() + ")");
		System.out.println(name(client) + " connected");
	}

	@Override
	protected synchronized void clientDisconnected(ConnectionToClient client) {
		System.out.println(name(client) + " disconnected");
		// also covers a client that was closed without sending "remove client"
		removePlayer(client);
	}

	/**
	 * OCSF stops its listening thread when something that is not a game client connects to the port
	 * (for example a port test). This server never asks to stop, so it starts listening again.
	 */
	@Override
	protected void serverStopped() {
		try {
			listen();
		} catch (IOException e) {
			System.out.println("The server stopped listening: " + e.getMessage());
		}
	}

	@Override
	protected void listeningException(Throwable exception) {
		System.out.println("A connection that is not a game client was dropped. The server keeps listening.");
	}
}
