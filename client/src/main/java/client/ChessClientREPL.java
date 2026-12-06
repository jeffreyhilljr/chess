package client;

import chess.*;
import client.websocket.ServerMessageObserver;
import client.websocket.WebSocketFacade;
import exception.ClientException;
import model.*;
import ui.EscapeSequences;
import websocket.messages.*;

import java.util.*;
import static ui.Format.*;
import static ui.BoardRenderer.*;

public class ChessClientREPL implements ServerMessageObserver {

    private enum State {
        SIGNED_OUT,
        SIGNED_IN,
        PLAYING,
        OBSERVING,
        QUIT
    }

    private State currentState = State.SIGNED_OUT;
    private final ServerFacade facade;
    private WebSocketFacade ws;
    private String authToken = null;
    private final List<Integer> gamesIDList = new ArrayList<>();
    private Integer currentGameInternalID = null;
    private ChessGame currentGame = null;
    private ChessGame.TeamColor currentTeam = null;
    Scanner scanner = new Scanner(System.in);

    public ChessClientREPL(ServerFacade facade) {
        this.facade = facade;
    }

    public void run() {
        System.out.println(welcome("Welcome to Chess! Here are some helpful commands:"));
        System.out.println(help());

        while (!currentState.equals(State.QUIT)) {
            System.out.print(prompt(currentState.toString()));
            String input = scanner.nextLine();
            String result;
            if (currentState == State.SIGNED_OUT) {
                result = handlePreLogin(input);
            } else if (currentState == State.SIGNED_IN) {
                result = handlePostLogin(input);
            } else if (currentState == State.PLAYING) {
                result = handlePlaying(input);
            } else {
                result = handleObserving(input);
            }
            if (result != null) {
                System.out.println(result);
            }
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
            return handleException(ex);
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
                case "observe" -> observeGame(params);
                case "list" -> listGames();
                case "quit" -> quit();
                case "clear" -> clear();
                default -> help();
            };
        } catch (ClientException ex) {
            return handleException(ex);
        }
    }

    private String handleException(ClientException ex) {
        return switch (ex.getStatusCode()) {
            case 0   -> "Unable to connect to the server";
            case 400 -> "Missing or invalid input - type help for usage";
            case 401 -> "Incorrect username or password";
            case 403 -> "That username is already taken";
            default  -> "Error: " + ex.getMessage();
        };
    }

    private String handlePlaying(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");
            String cmd = (tokens.length > 0) ? tokens[0] : "help";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return switch (cmd) {
                case "redraw" -> redrawBoard();
                case "move" -> makeMove(params);
                case "leave" -> leaveGame();
                case "resign" -> resign();
                case "highlight" -> highlightLegalMoves(params);
                case "quit" -> quit();
                default -> help();
            };
        } catch (ClientException ex) {
            return handleException(ex);
        }
    }

    private String handleObserving(String input) {
        try {
            String[] tokens = input.toLowerCase().split(" ");
            String cmd = (tokens.length > 0) ? tokens[0] : "help";
            String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
            return switch (cmd) {
                case "redraw" -> redrawBoard();
                case "leave" -> leaveGame();
                case "highlight" -> highlightLegalMoves(params);
                case "quit" -> quit();
                default -> help();
            };
        } catch (ClientException ex) {
            return handleException(ex);
        }
    }

    private String quit() {
        currentState = State.QUIT;
        return "Quitting...";
    }

    private String clear() throws ClientException {
        facade.clear();
        currentState = State.SIGNED_OUT;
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
        currentState = State.SIGNED_IN;
        return "Registered and logged in as " + result.username();
    }

    private String login(String[] params) throws ClientException {
        if (params.length != 2) {
            return "Usage: login <USERNAME> <PASSWORD>";
        }
        var result = facade.login(new LoginRequest(params[0], params[1]));
        authToken = result.authToken();
        currentState = State.SIGNED_IN;
        return "Logged in as " + result.username();
    }

    private String logout() throws ClientException {
        facade.logout(authToken);
        currentState = State.SIGNED_OUT;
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
        try {
            int num = Integer.parseInt(params[0]);
            if (num < 1 || num > gamesIDList.size()) {
                return "Must select existing game - type list to see games";
            }
            if (Objects.equals(params[1], "white") || Objects.equals(params[1], "black")) {
                facade.joinGame(authToken, new JoinGameRequest(ChessGame.TeamColor.valueOf(params[1].toUpperCase()),
                        gamesIDList.get(Integer.parseInt(params[0]) - 1)));
                currentGameInternalID = Integer.parseInt(params[0]);
                currentTeam = ChessGame.TeamColor.valueOf(params[1].toUpperCase());
                currentState = State.PLAYING;
                ws = new WebSocketFacade(facade.getServerUrl(), this);
                ws.connect(authToken, gamesIDList.get(Integer.parseInt(params[0]) - 1));

                return "Joined game " + params[0] + " as " + params[1].toUpperCase();
            }
        } catch (NumberFormatException ex) {
            return "Usage: join <ID> [WHITE|BLACK]";
        }
        return "Usage: join <ID> [WHITE|BLACK]";
    }

    private String observeGame(String[] params) throws ClientException {
        if (params.length != 1) {
            return "Usage: observe <ID>";
        }
        try {
            int num = Integer.parseInt(params[0]);
            if (num < 1 || num > gamesIDList.size()) {
                return "Must select existing game - type list to see games";
            }
            currentState = State.OBSERVING;
            currentGameInternalID = Integer.parseInt(params[0]);
            ws = new WebSocketFacade(facade.getServerUrl(), this);
            ws.connect(authToken, gamesIDList.get(Integer.parseInt(params[0]) - 1));

            return "Observing game " + params[0];
        } catch (NumberFormatException ex) {
            return "Usage: observe <ID>";
        }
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
        sb.append(listGamesHeader("#", "GameName", "WhiteUser", "BlackUser")).append("\n");
        for (int i = 0; i < gamesIDList.size(); i++) {
            var game = byID.get(gamesIDList.get(i));
            sb.append(listGamesLine(String.valueOf(i + 1), game.gameName(), game.whiteUsername(), game.blackUsername()));
            if (i + 1 < gamesIDList.size()) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private String redrawBoard() {
        return renderBoard(currentTeam, currentGame);
    }

    private String makeMove(String[] params) throws ClientException {
        if (params.length != 2) {
            return "Usage: move <CURRENT_LOCATION> <MOVE_LOCATION>";
        }

        if (params[0].length() != 2 || params[1].length() != 2) {
            return "Please type the column letter then the row number for each move location (ex: a1)";
        }

        if (!Character.isLetter(params[0].charAt(0)) || !Character.isLetter(params[1].charAt(0))) {
            return "Please type the column letter then the row number for each move location (ex: a1)";
        }

        if (!Character.isDigit(params[0].charAt(1)) || !Character.isDigit(params[1].charAt(1))) {
            return "Please type the column letter then the row number for each move location (ex: a1)";
        }

        if (params[0].charAt(0) > 'h' || params[1].charAt(0) > 'h') {
            return "Please type a valid column letter and row number combination";
        }

        if (params[0].charAt(1) > '8' || params[0].charAt(1) < '1' || params[1].charAt(1) > '8' || params[1].charAt(1) < '1') {
            return "Please type a valid column letter and row number combination";
        }

        int startColumn = params[0].charAt(0) - 'a' + 1;
        int endColumn = params[1].charAt(0) - 'a' + 1;

        int startRow = Integer.parseInt(params[0].substring(1));
        int endRow = Integer.parseInt(params[1].substring(1));

        ChessPiece.PieceType promotionPiece = null;

        if (currentGame.getBoard().getPiece(new ChessPosition(startRow, startColumn)).getPieceType() == ChessPiece.PieceType.PAWN) {
            if (currentTeam == ChessGame.TeamColor.WHITE && endRow == 8) {
                System.out.print("Promote to [q/r/b/n]: ");
                String pieceChar = scanner.nextLine().trim();
                if (pieceChar.equals("q")) {
                    promotionPiece = ChessPiece.PieceType.QUEEN;
                } else if (pieceChar.equals("r")) {
                    promotionPiece = ChessPiece.PieceType.ROOK;
                } else if (pieceChar.equals("b")) {
                    promotionPiece = ChessPiece.PieceType.BISHOP;
                } else if (pieceChar.equals("n")) {
                    promotionPiece = ChessPiece.PieceType.KNIGHT;
                } else {
                    return "please select the promotion piece by typing a the corresponding letter";
                }
            }
        }

        ChessMove move = new ChessMove(new ChessPosition(startRow, startColumn), new ChessPosition(endRow, endColumn), promotionPiece);
        ws.makeMove(authToken, gamesIDList.get(currentGameInternalID - 1), move);

        return null;
    }

    private String leaveGame() throws ClientException {
        ws.leave(authToken, gamesIDList.get(currentGameInternalID - 1));
        ws.close();
        ws = null;

        currentState = State.SIGNED_IN;
        currentGameInternalID = null;
        currentTeam = null;
        currentGame = null;

        return "Welcome back";
    }

    private String resign() throws ClientException {
        System.out.print("Are you sure? [y/n]: ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equals("y")) {
            ws.resign(authToken, gamesIDList.get(currentGameInternalID - 1));
            return null;
        } else if (confirmation.equals("n")){
            return "You have not resigned from the game";
        } else {
            return "You must select one of the options [y/n]";
        }
    }

    private String highlightLegalMoves(String[] params) {
        if (params.length != 1) {
            return "highlight <PIECE_LOCATION>";
        }

        if (params[0].length() != 2) {
            return "Please type the column letter then the row number for the piece location (ex: a1)";
        }

        if (!Character.isLetter(params[0].charAt(0)) || !Character.isDigit(params[0].charAt(1))) {
            return "Please type the column letter then the row number for the piece location (ex: a1)";
        }

        if (params[0].charAt(0) > 'h' || params[0].charAt(1) > '8' || params[0].charAt(1) < '1') {
            return "Please type a valid column letter and row number combination";
        }

        int col = params[0].charAt(0) - 'a' + 1;
        int row = Integer.parseInt(params[0].substring(1));

        ChessPosition piecePosition = new ChessPosition(row, col);

        Collection<ChessMove> validMoves = currentGame.validMoves(piecePosition);

        return renderValidMoves(currentTeam, currentGame, piecePosition, validMoves);
    }

    private String help() {
        if (currentState == State.SIGNED_OUT) {
            return String.join("\n",
                    helpLine("help", "with possible commands"),
                    helpLine("register <USERNAME> <PASSWORD> <EMAIL>", "to create an account"),
                    helpLine("login <USERNAME> <PASSWORD>", "to play chess"),
                    helpLine("quit", "playing chess"),
                    helpLine("clear", "all data"));
        } else if (currentState == State.SIGNED_IN) {
            return String.join("\n",
                    helpLine("help", "with possible commands"),
                    helpLine("create <NAME>", "a game"),
                    helpLine("join <ID> [WHITE|BLACK]", "a game"),
                    helpLine("observe <ID>", "a game"),
                    helpLine("list", "all games"),
                    helpLine("logout", "when you are done"),
                    helpLine("quit", "playing chess"),
                    helpLine("clear", "all data"));
        } else if (currentState == State.PLAYING) {
            return String.join("\n",
                    helpLine("help", "with possible commands"),
                    helpLine("redraw", "chess board"),
                    helpLine("move <CURRENT_LOCATION> <MOVE_LOCATION>", "a chess piece"),
                    helpLine("leave", "the game"),
                    helpLine("resign", "from the game"),
                    helpLine("highlight <PIECE_LOCATION>", "legal moves"),
                    helpLine("quit", "playing chess"));
        } else {
            return String.join("\n",
                    helpLine("help", "with possible commands"),
                    helpLine("redraw", "chess board"),
                    helpLine("leave", "the game"),
                    helpLine("highlight <PIECE_LOCATION>", "legal moves"),
                    helpLine("quit", "playing chess"));
        }

    }

    @Override
    public void notify(ServerMessage message) {
        System.out.print("\r" + EscapeSequences.ERASE_LINE);
        switch (message.getServerMessageType()) {
            case LOAD_GAME -> {
                currentGame = ((LoadGameMessage) message).getGame();
                System.out.print(renderBoard(currentTeam, currentGame));
            }
            case NOTIFICATION -> System.out.print(((NotificationMessage) message).getMessage());
            case ERROR -> System.out.print(((ErrorMessage) message).getErrorMessage());
        }
        System.out.print("\n" + prompt(currentState.toString()));
    }
}
