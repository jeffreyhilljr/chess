package server;

import io.javalin.*;
import dataaccess.*;
import dataaccess.sql.*;
import server.websocket.ConnectionManager;
import server.websocket.WebSocketHandler;
import service.*;
import exception.ServiceException;

public class Server {

    private final Javalin javalin;

    public Server() {
        AuthDAO authDAO;
        GameDAO gameDAO;
        UserDAO userDAO;

        try {
            authDAO = new SQLAuthDAO();
            gameDAO = new SQLGameDAO();
            userDAO = new SQLUserDAO();
        } catch (DataAccessException ex) {
            throw new RuntimeException("Unable to initialize database", ex);
        }

        ClearService clearService = new ClearService(authDAO, gameDAO, userDAO);
        GameService gameService = new GameService(authDAO, gameDAO);
        UserService userService = new UserService(authDAO, userDAO);

        ServerHandler serverHandler = new ServerHandler(clearService, gameService, userService);
        ConnectionManager connections = new ConnectionManager();
        WebSocketHandler webSocketHandler = new WebSocketHandler(connections, gameService, userService);

        javalin = Javalin.create(config -> config.staticFiles.add("web"))
                .delete("/db", serverHandler::clear)
                .post("/user", serverHandler::register)
                .post("/session", serverHandler::login)
                .delete("/session", serverHandler::logout)
                .get("/game", serverHandler::listGames)
                .post("/game", serverHandler::createGame)
                .put("/game", serverHandler::joinGame)
                .exception(DataAccessException.class, serverHandler::handleDataAccessException)
                .exception(ServiceException.class, serverHandler::handleServiceException)
                .exception(Exception.class, serverHandler::handleException)
                .ws("/ws", ws -> {
                    ws.onConnect(webSocketHandler);
                    ws.onMessage(webSocketHandler);
                    ws.onClose(webSocketHandler);
                });
    }

    public int run(int desiredPort) {
        javalin.start(desiredPort);
        return javalin.port();
    }

    public void stop() {
        javalin.stop();
    }
}
