# Lab 7 - Multiplayer Tic-Tac-Toe (OCSF + EventBus)

A tic-tac-toe game for two players. Each player runs a JavaFX client, and the two clients talk through an OCSF server.
The project is built on the course template (OCSF Mediator Example).

## Running the jars
Java 17 or newer is needed. The two jars are in the `jars` folder.

1. Start the server: `java -jar server.jar`
   It listens on port 3000. For another port: `java -jar server.jar 5555`
2. Start a client for each player: `java -jar client.jar`
3. In the client window type the server's address and port and press **Connect**.
   - Same computer as the server: `localhost`
   - Another computer: the IPv4 address of the server's computer (run `ipconfig` there). Both computers must be on the same network. If Windows Firewall asks about Java on the server's computer, allow it.
4. The first player waits. When the second player connects, the game starts.
5. Click an empty cell when it is your turn. When the game ends, **New game** starts another round.

`client.jar` holds the Windows version of JavaFX. On new Java versions the terminal shows a few JavaFX warnings; they do no harm.

## Running from IntelliJ (Maven)
1. Run Maven `install` **in the parent project**.
2. Run the server using the `exec:java` goal in the server module.
3. Run the client using the `javafx:run` goal in the client module. For two players, allow multiple instances in the run configuration.

## Structure
1. **entities** - the messages that travel between the client and the server.
2. **server** - the OCSF server. The game and its rules are here.
3. **client** - the JavaFX client. It shows the board and sends the clicks.

## Messages

| Message | Direction | Meaning |
|---|---|---|
| `"add client"` | client -> server | I want to play |
| `Move` | client -> server | I clicked this cell (row, column) |
| `"new game"` | client -> server | another round, after a game ended |
| `"remove client"` | client -> server | I am leaving |
| `GameStart` | server -> one player | a game starts, you are X (or O) |
| `BoardUpdate` | server -> both players | the board, whose turn it is, and the status of the game |
| `Warning` | server -> one player | your move was not allowed |

## How it works

**Server.** `SimpleServer` keeps one waiting client and a map from every playing client to his `Game`.
The first client that asks to play waits. When a second one asks, the server makes a `Game` for the two of them.
`Game` chooses at random who is X and who is O, and (separately) who plays first.
It keeps the board, the turn and the status. Each player gets his own `GameStart`, and both get the same `BoardUpdate`.

For every `Move` the server checks that the game is on, that it is this player's turn and that the cell is empty.
Then it updates the board, checks for a win or a draw, and sends a `BoardUpdate` to both players.
A move that is not allowed gets a `Warning`, sent only to the player who made it.
If a player disconnects, the other player is told and waits for a new opponent.

**Client.** The first screen (`ConnectController`) opens the connection to the address and port that the player typed.
`SimpleClient.handleMessageFromServer` wraps each message from the server in an event and posts it on the EventBus.
`GameController` subscribes to the game events and redraws the board. `App` subscribes to the `Warning` event and shows it in a pop-up, as in the template.
The events arrive on the OCSF thread, so the screen is updated inside `Platform.runLater`.
The client does not decide anything about the game: a click only sends a `Move`, and the board changes when the server answers.

## Building the jars
`mvn clean install` in the parent project builds both jars in the `target` folders. We copied them by hand into `jars`:
- `client/target/client-0.0.1-SNAPSHOT.jar` is `jars/client.jar`
- `server/target/server-0.0.1-SNAPSHOT-jar-with-dependencies.jar` is `jars/server.jar`
