package client;

import chess.ChessGame;
import exception.ClientException;
import model.*;
import java.util.*;
import static ui.Format.*;

public class ChessClientREPL {
    private enum State {
        SIGNEDOUT,
        SIGNEDIN,
        QUIT
    }

    private State currentState = State.SIGNEDOUT;
    private final ServerFacade facade;
    private String authToken = null;
    private final List<Integer> gamesIDList = new ArrayList<>();

    public ChessClientREPL(ServerFacade facade) {
        this.facade = facade;
    }

    public void run() {
        System.out.println(welcome("Welcome to Chess! Here are some helpful commands:"));
        Scanner scanner = new Scanner(System.in);
        System.out.println(help());

        while (!currentState.equals(State.QUIT)) {
            String input = scanner.nextLine();
            String result;
            if (currentState == State.SIGNEDOUT) {
                result = handlePreLogin(input);
            } else {
                result = handlePostLogin(input);
            }
            System.out.println(result);
        }
    }

    private String handlePreLogin(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");
            String cmd = (tokens.length > 0) ? tokens[0] : "help";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return switch (cmd) {
                case "register" -> register(params);
                case "login" -> login(params);
                case "quit" -> quit();
                case "clear" -> clear();
                default -> help();
            };
        } catch (ClientException ex) {
            return switch (ex.getStatusCode()) {
                case 0   -> "Unable to connect to the server.";
                case 400 -> "Missing or invalid input. Type help for usage.";
                case 401 -> "Incorrect username or password.";
                case 403 -> "That username is already taken.";
                default  -> "Error: " + ex.getMessage();
            };
        }
    }

    private String handlePostLogin(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");
            String cmd = (tokens.length > 0) ? tokens[0] : "help";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return switch (cmd) {
                case "logout" -> logout();
                case "create" -> creatGame(params);
                case "join" -> joinGame(params);
                case "list" -> listGames();
                case "quit" -> quit();
                case "clear" -> clear();
                default -> help();
            };
        } catch (ClientException ex) {
            return switch (ex.getStatusCode()) {
                case 0   -> "Unable to connect to the server.";
                case 400 -> "Missing or invalid input. Type help for usage.";
                case 401 -> "Incorrect username or password.";
                case 403 -> "That username is already taken.";
                default  -> "Error: " + ex.getMessage();
            };
        }
    }

    private String quit() {
        System.exit(0);
        return "Quitting...";
    }

    private String clear() throws ClientException {
        facade.clear();
        currentState = State.SIGNEDOUT;
        authToken = null;
        gamesIDList.clear();
        return "All data cleared";
    }

    private String register(String[] params) throws ClientException {
        if (params.length != 3) {
            return "Usage: register <USERNAME> <PASSWORD> <EMAIL>";
        }
        var result = facade.register(new RegisterRequest(params[0], params[1], params[2]));
        authToken = result.authToken();
        currentState = State.SIGNEDIN;
        return "Registered and logged in as " + result.username();
    }

    private String login(String[] params) throws ClientException {
        if (params.length != 2) {
            return "Usage: login <USERNAME> <PASSWORD>";
        }
        var result = facade.login(new LoginRequest(params[0], params[1]));
        authToken = result.authToken();
        currentState = State.SIGNEDIN;
        return "Logged in as " + result.username();
    }

    private String logout() throws ClientException {
        facade.logout(authToken);
        currentState = State.SIGNEDOUT;
        authToken = null;
        return "Logged out";
    }

    private String creatGame(String[] params) throws ClientException {
        if (params.length != 1) {
            return "Usage: create <NAME>";
        }
        var result = facade.createGame(authToken, new CreateGameRequest(params[0]));
        gamesIDList.add(result.gameID());
        return "Created game: " + params[0];
    }

    private String joinGame(String[] params) throws ClientException {
        if (params.length != 2) {
            return "Usage: join <ID> [WHITE|BLACK]";
        }
        if (Objects.equals(params[1], "white") || Objects.equals(params[1], "black")) {
            facade.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.valueOf(params[1].toUpperCase()), gamesIDList.get(Integer.parseInt(params[0]))));
            return "Joined game " + params[0] + " as " + params[1].toUpperCase();
        }
        return "Usage: join <ID> [WHITE|BLACK]";
    }

    private String listGames() throws ClientException {
        var result = facade.listGames(authToken);
        List<GameDataSummary> games = new ArrayList<>(result.games());
        if (games.isEmpty()) {
            return "No games found";
        }

        for (GameDataSummary game : games) {
            if (!gamesIDList.contains(game.gameID())) {
                gamesIDList.add(game.gameID());
            }
        }

        Map<Integer, GameDataSummary> byID = new HashMap<>();
        for (GameDataSummary game: games) {
            byID.put(game.gameID(), game);
        }

        var sb = new StringBuilder();
        for (Integer integer : gamesIDList) {
            var game = byID.get(integer);
            sb.append("   ").append(game.gameID()).append(": ")
                    .append(game.gameName()).append(" ")
                    .append("White - ").append(game.whiteUsername()).append(", ")
                    .append("Black - ").append(game.blackUsername()).append("\n");
        }
        return sb.toString();
    }

    private String help() {
        if (currentState == State.SIGNEDOUT) {
            return """
                    - register <USERNAME> <PASSWORD> <EMAIL> - to create an account
                    - login <USERNAME> <PASSWORD - to play chess
                    - quit - playing chess
                    - help - with possible commands
                    - clear - all data
                    """;
        }
        return """
                - create <NAME> - a game
                - list - games
                - join <ID> [WHITE|BLACK] - a game
                - observe <ID> - a game
                - logout - when you are done
                - quit - playing chess
                - help - with possible commands
                - clear - all data
                """;
    }
}
