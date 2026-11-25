package client.websocket;

import com.google.gson.Gson;
import exception.ClientException;
import jakarta.websocket.*;
import websocket.commands.UserGameCommand;
import websocket.messages.NotificationMessage;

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
                NotificationMessage notificationMessage = gson.fromJson(message, NotificationMessage.class);
                serverMessageObserver.notify(notificationMessage);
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

    public void send(Object command) throws ClientException {
        try {
            session.getBasicRemote().sendText(gson.toJson(command));
        } catch (Exception ex) {
            throw new ClientException(0, ex.getMessage());
        }
    }
}
