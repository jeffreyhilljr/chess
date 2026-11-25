package server.websocket;

import chess.ChessMove;
import com.google.gson.Gson;
import io.javalin.websocket.*;
import org.jetbrains.annotations.NotNull;
import org.eclipse.jetty.websocket.api.Session;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {

    private final ConnectionManager connections;

    public WebSocketHandler(ConnectionManager connections) {
        this.connections = connections;
    }

    @Override
    public void handleConnect(@NotNull WsConnectContext ctx) throws Exception {
        System.out.println("Websocket connected");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext ctx) throws Exception {
        Gson gson = new Gson();
        UserGameCommand command = gson.fromJson(ctx.message(), UserGameCommand.class);
        switch (command.getCommandType()) {
            case CONNECT -> connect(command, ctx.session);
            case MAKE_MOVE -> {
                MakeMoveCommand moveCommand = gson.fromJson(ctx.message(), MakeMoveCommand.class);
                makeMove(moveCommand.getMove(), ctx.session);
            }
            case LEAVE -> leave(ctx.session);
            case RESIGN -> resign(ctx.session);
        }
    }

    @Override
    public void handleClose(@NotNull WsCloseContext ctx) throws Exception {
        System.out.println("Websocket closed");
        leave(ctx.session);
    }

    public void connect(UserGameCommand command, Session session) {
        connections.add(command.getGameID(), session);
        var message = String.format("%s joined game as %s", "test", "test");
    }

    public void makeMove(ChessMove move, Session session) {
        //add code here
    }

    public void leave(Session session) {
        //add code here
    }

    public void resign(Session session) {
        //add code here
    }

    private void getContext(String authToken, int gameID) {
        //add code here
    }
}
