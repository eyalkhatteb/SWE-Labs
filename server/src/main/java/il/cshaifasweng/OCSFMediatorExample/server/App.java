package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

/**
 * Starts the game server.
 * The port is 3000, or the first argument: java -jar server.jar 5555
 */
public class App
{

	private static SimpleServer server;

	public static void main(String[] args)
	{
		int port = 3000;
		if (args.length > 0) {
			try {
				port = Integer.parseInt(args[0]);
			} catch (NumberFormatException e) {
				System.out.println("The port must be a number, for example: java -jar server.jar 3000");
				return;
			}
		}
		if (port < 1 || port > 65535) {
			System.out.println("The port must be between 1 and 65535");
			return;
		}

		server = new SimpleServer(port);
		try {
			server.listen();
			System.out.println("Server is listening on port " + port + " (Ctrl+C stops it)");
		} catch (IOException e) {
			System.out.println("Could not listen on port " + port + ". Is another server already running?");
		}
	}
}
