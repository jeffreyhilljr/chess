package client.websocket;

import chess.ChessMove;
import com.google.gson.Gson;
import exception.ClientException;
import jakarta.websocket.*;
import websocket.commands.*;
import websocket.messages.*;

import java.io.IOException;
import java.net.URI;

public class WebSocketFacade extends Endpoint {

    private final Session session;
    private final Gson gson = new Gson();

    public WebSocketFacade(String url, ServerMessageObserver serverMessageObserver) throws ClientException {
        try {
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);

            this.session.addMessageHandler(String.class, message -> {
                ServerMessage base = gson.fromJson(message, ServerMessage.class);
                ServerMessage parsed = switch (base.getServerMessageType()) {
                    case LOAD_GAME    -> gson.fromJson(message, LoadGameMessage.class);
                    case NOTIFICATION -> gson.fromJson(message, NotificationMessage.class);
                    case ERROR        -> gson.fromJson(message, ErrorMessage.class);
                };
                serverMessageObserver.notify(parsed);
            });
        } catch (Exception ex) {
            throw new ClientException(0, ex.getMessage());
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {
    }

    public void connect(String authToken, int gameID) throws ClientException {
        send(new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, gameID));
    }

    public void leave(String authToken, int gameID) throws ClientException {
        send(new UserGameCommand(UserGameCommand.CommandType.LEAVE, authToken, gameID));
    }

    public void makeMove(String authToken, int gameID, ChessMove move) throws ClientException {
        send(new MakeMoveCommand(authToken, gameID, move));
    }

    public void resign(String authToken, int gameID) throws ClientException {
        send(new UserGameCommand(UserGameCommand.CommandType.RESIGN, authToken, gameID));
    }

    public void close() {
        try {
            session.close();
        } catch (IOException ignored) {}
    }

    private void send(Object command) throws ClientException {
        try {
            session.getBasicRemote().sendText(gson.toJson(command));
        } catch (Exception ex) {
            throw new ClientException(0, ex.getMessage());
        }
    }
}
