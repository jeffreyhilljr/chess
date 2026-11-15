package client;

import chess.ChessGame;
import exception.ClientException;
import model.*;
import org.junit.jupiter.api.*;
import server.Server;


public class ServerFacadeTests {

    private static Server server;
    private static ServerFacade sf;
    private String authToken;

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(0);
        System.out.println("Started test HTTP server on " + port);
        sf = new ServerFacade(port);
    }

    @BeforeEach
    void clearData() throws ClientException {
        sf.clear();
        RegisterResult registerResult = sf.register(new RegisterRequest("user1", "12345", "test@gmail.com"));
        authToken = registerResult.authToken();
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }


    @Test
    public void registerWorks() throws ClientException {
        sf.clear();
        RegisterResult registerResult = sf.register(new RegisterRequest("user2", "54321", "test2@gmail.com"));
        Assertions.assertNotNull(registerResult.authToken());
    }

    @Test
    public void registerSameUsername() throws ClientException {
        Assertions.assertThrows(ClientException.class,
                () -> sf.register(new RegisterRequest("user1", "54321", "test2@gmail.com")));
    }

    @Test
    public void loginWorks() throws ClientException {
        LoginResult loginResult = sf.login(new LoginRequest("user1", "12345"));
        Assertions.assertNotNull(loginResult.authToken());
    }

    @Test
    public void loginUsernameDoesntExist() throws ClientException {
        Assertions.assertThrows(ClientException.class,
                () -> sf.login(new LoginRequest("user0", "12345")));
    }

    @Test
    public void loginWrongPassword() throws ClientException {
        Assertions.assertThrows(ClientException.class,
                () -> sf.login(new LoginRequest("user1", "11111")));
    }

    @Test
    public void logoutWorks() throws ClientException {
        sf.logout(authToken);
        Assertions.assertThrows(ClientException.class, () -> sf.listGames(authToken));
    }

    @Test
    public void createGameWorks() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        Assertions.assertNotNull(createGameResult.gameID());
    }

    @Test
    public void createGameNoAuth() throws ClientException {
        Assertions.assertThrows(ClientException.class,
                () -> sf.createGame(null, new CreateGameRequest("game1")));
    }

    @Test
    public void createGameLoggedOut() throws ClientException {
        sf.logout(authToken);
        Assertions.assertThrows(ClientException.class,
                () -> sf.createGame(authToken, new CreateGameRequest("game1")));
    }

    @Test
    public void joinGameWorksWhite() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        sf.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.WHITE, createGameResult.gameID()));
        ListGamesResult listGamesResult = sf.listGames(authToken);
        GameDataSummary game = listGamesResult.games().iterator().next();
        Assertions.assertEquals("user1", game.whiteUsername());
        Assertions.assertNull(game.blackUsername());
    }

    @Test
    public void joinGameWorksBlack() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        sf.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.BLACK, createGameResult.gameID()));
        ListGamesResult listGamesResult = sf.listGames(authToken);
        GameDataSummary game = listGamesResult.games().iterator().next();
        Assertions.assertEquals("user1", game.blackUsername());
        Assertions.assertNull(game.whiteUsername());
    }

    @Test
    public void joinGameRejoin() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        sf.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.WHITE, createGameResult.gameID()));
        sf.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.WHITE, createGameResult.gameID()));
        ListGamesResult listGamesResult = sf.listGames(authToken);
        GameDataSummary game = listGamesResult.games().iterator().next();
        Assertions.assertEquals("user1", game.whiteUsername());
    }

    @Test
    public void joinGameUsernameAlreadyTaken() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        sf.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.WHITE, createGameResult.gameID()));
        RegisterResult registerResult = sf.register(new RegisterRequest("user2", "54321", "test2@gmail.com"));
        Assertions.assertThrows(ClientException.class,
                () -> sf.joinGame(registerResult.authToken(), new JoinGameRequest(ChessGame.TeamColor.WHITE, createGameResult.gameID())));
    }

    @Test
    public void listGamesWorks() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        ListGamesResult listGamesResult = sf.listGames(authToken);
        Assertions.assertNotNull(listGamesResult.games());
        Assertions.assertFalse(listGamesResult.games().isEmpty());
    }

    @Test
    public void listMultipleGames() throws ClientException {
        CreateGameResult createGameResult = sf.createGame(authToken, new CreateGameRequest("game1"));
        CreateGameResult createGameResult2 = sf.createGame(authToken, new CreateGameRequest("game2"));
        ListGamesResult listGamesResult = sf.listGames(authToken);
        Assertions.assertNotNull(listGamesResult.games());
        Assertions.assertEquals(2, listGamesResult.games().size());
    }

    @Test
    public void clearWorks() throws ClientException {
        sf.clear();
        Assertions.assertThrows(ClientException.class,
                () -> sf.login(new LoginRequest("user1", "12345")));
    }
}
