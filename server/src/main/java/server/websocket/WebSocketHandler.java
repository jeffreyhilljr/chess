package server.websocket;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import com.google.gson.Gson;
import dataaccess.DataAccessException;
import exception.ServiceException;
import io.javalin.websocket.*;
import model.*;
import org.jetbrains.annotations.NotNull;
import org.eclipse.jetty.websocket.api.Session;
import service.*;
import websocket.commands.*;
import websocket.messages.*;

import java.util.Objects;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {

    private final ConnectionManager connections;
    private final GameService gameService;
    private final UserService userService;

    public WebSocketHandler(ConnectionManager connections, GameService gameService, UserService userService) {
        this.connections = connections;
        this.gameService = gameService;
        this.userService = userService;
    }

    @Override
    public void handleConnect(@NotNull WsConnectContext ctx) throws Exception {
        System.out.println("Websocket connected");
        ctx.enableAutomaticPings();
    }

    @Override
    public void handleMessage(@NotNull WsMessageContext ctx) throws Exception {
        try {
            Gson gson = new Gson();
            UserGameCommand command = gson.fromJson(ctx.message(), UserGameCommand.class);
            switch (command.getCommandType()) {
                case CONNECT -> connect(command, ctx.session);
                case MAKE_MOVE -> {
                    MakeMoveCommand moveCommand = gson.fromJson(ctx.message(), MakeMoveCommand.class);
                    makeMove(moveCommand, ctx.session);
                }
                case LEAVE -> leave(command, ctx.session);
                case RESIGN -> resign(command, ctx.session);
            }
        } catch (Exception ex) {
            connections.sendToOne(ctx.session, new ErrorMessage("Error: " + ex.getMessage()));
        }
    }

    @Override
    public void handleClose(@NotNull WsCloseContext ctx) throws Exception {
        System.out.println("Websocket closed");
        connections.remove(ctx.session);
    }

    public void connect(UserGameCommand command, Session session) throws ServiceException, DataAccessException {
        PlayerInfo context = getContext(command.getAuthToken(), command.getGameID());
        connections.add(command.getGameID(), session);
        connections.sendToOne(session, new LoadGameMessage(context.gameData().chessGame()));
        connections.broadcast(command.getGameID(), session, new NotificationMessage(context.username() + " joined as " + context.role()));
    }

    public void makeMove(MakeMoveCommand makeMoveCommand, Session session) throws ServiceException, DataAccessException {
        String authToken = makeMoveCommand.getAuthToken();
        int gameID = makeMoveCommand.getGameID();
        ChessMove move = makeMoveCommand.getMove();
        ChessGame preMoveGame = gameService.getGame(gameID, authToken).chessGame();
        ChessPiece piece = preMoveGame.getBoard().getPiece(move.getStartPosition());

        MoveResult moveResult = gameService.makeMove(authToken, gameID, move);
        connections.broadcast(gameID, null, new LoadGameMessage(moveResult.game()));
        String moveMessage = moveResult.moveUsername() + " moved " + piece.getPieceType().toString().toLowerCase()
                + " " + moveResult.move().getStartPosition().toConsole() + " to " + moveResult.move().getEndPosition().toConsole();
        connections.broadcast(gameID, session, new NotificationMessage(moveMessage));
        if (moveResult.status() != null) {
            connections.broadcast(gameID, null, new NotificationMessage(moveResult.status()));
        }
    }

    public void leave(UserGameCommand userGameCommand, Session session) throws ServiceException, DataAccessException {
        String authToken = userGameCommand.getAuthToken();
        int gameID = userGameCommand.getGameID();
        String username = gameService.leaveGame(authToken, gameID);
        connections.broadcast(gameID, session, new NotificationMessage(username + " has left the game"));
        connections.remove(gameID, session);
    }

    public void resign(UserGameCommand userGameCommand, Session session) throws ServiceException, DataAccessException {
        String authToken = userGameCommand.getAuthToken();
        int gameID = userGameCommand.getGameID();
        String username = gameService.resign(authToken, gameID);
        connections.broadcast(gameID, null, new NotificationMessage(username + " has resigned. The game is over."));
    }

    private PlayerInfo getContext(String authToken, int gameID) throws ServiceException, DataAccessException {
        GameData game = gameService.getGame(gameID, authToken);
        AuthData auth = userService.getUsernameByAuth(authToken);
        PlayerInfo.Role role;
        if (Objects.equals(game.whiteUsername(), auth.username())) {
            role = PlayerInfo.Role.WHITE;
        } else if (Objects.equals(game.blackUsername(), auth.username())) {
            role = PlayerInfo.Role.BLACK;
        } else {
            role = PlayerInfo.Role.OBSERVER;
        }
        return new PlayerInfo(auth.username(), game, role);
    }
}
