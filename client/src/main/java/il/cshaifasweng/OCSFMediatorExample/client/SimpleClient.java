package il.cshaifasweng.OCSFMediatorExample.client;

import org.greenrobot.eventbus.EventBus;

import il.cshaifasweng.OCSFMediatorExample.client.ocsf.AbstractClient;
import il.cshaifasweng.OCSFMediatorExample.entities.BoardUpdate;
import il.cshaifasweng.OCSFMediatorExample.entities.GameStart;
import il.cshaifasweng.OCSFMediatorExample.entities.Warning;

public class SimpleClient extends AbstractClient {

	private static SimpleClient client = null;

	private SimpleClient(String host, int port) {
		super(host, port);
	}

	/**
	 * OCSF calls this method on its own thread (not the JavaFX thread) for every message from the server.
	 * The message is wrapped in an event and posted on the EventBus.
	 * Whoever subscribed to that kind of event gets it; this class does not know the screens.
	 */
	@Override
	protected void handleMessageFromServer(Object msg) {
		if (msg.getClass().equals(GameStart.class)) {
			EventBus.getDefault().post(new GameStartEvent((GameStart) msg));
		}
		else if (msg.getClass().equals(BoardUpdate.class)) {
			EventBus.getDefault().post(new BoardUpdateEvent((BoardUpdate) msg));
		}
		else if (msg.getClass().equals(Warning.class)) {
			EventBus.getDefault().post(new WarningEvent((Warning) msg));
		}
		else{
			String message = msg.toString();
			System.out.println(message);
		}
	}

	/** OCSF calls this method when the connection breaks, for example when the server is closed. */
	@Override
	protected void connectionException(Exception exception) {
		EventBus.getDefault().post(new ConnectionLostEvent());
	}

	/** The default address is localhost:3000. The connect screen changes it with setHost and setPort. */
	public static SimpleClient getClient() {
		if (client == null) {
			client = new SimpleClient("localhost", 3000);
		}
		return client;
	}

}
