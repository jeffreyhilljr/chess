package service;

import chess.ChessGame;
import chess.ChessMove;
import chess.ChessPiece;
import chess.InvalidMoveException;
import dataaccess.*;
import exception.AlreadyTakenException;
import exception.BadRequestException;
import exception.ServiceException;
import exception.UnauthorizedException;
import model.*;

import java.util.Objects;

public class GameService {
    private final AuthDAO authDAO;
    private final GameDAO gameDAO;

    public GameService (AuthDAO authDAO, GameDAO gameDAO) {
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    public GameData getGame(int gameID, String authToken) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        return gameDAO.getGame(gameID);
    }

    public ListGamesResult listGames(String authToken) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        return new ListGamesResult(gameDAO.listGames());
    }


    public CreateGameResult createGame(CreateGameRequest createGameRequest, String authToken) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        if (createGameRequest == null) {
            throw new BadRequestException();
        }

        String gameName = createGameRequest.gameName();

        if (gameName == null || gameName.isBlank()) {
            throw new BadRequestException();
        }

        GameData game = new GameData(0, null, null, gameName, new ChessGame());
        GameData newGame = gameDAO.createGame(game);

        return new CreateGameResult(newGame.gameID());
    }


    public void joinGame(JoinGameRequest joinGameRequest, String authToken) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        ChessGame.TeamColor playerColor = joinGameRequest.playerColor();
        int gameID = joinGameRequest.gameID();

        GameData game = gameDAO.getGame(gameID);

        if (game == null) {
            throw new BadRequestException();
        }

        if (playerColor == ChessGame.TeamColor.WHITE) {
            if (game.whiteUsername() != null && !game.whiteUsername().equals(authData.username())) {
                throw new AlreadyTakenException();
            }
        } else if (playerColor == ChessGame.TeamColor.BLACK) {
            if (game.blackUsername() != null && !game.blackUsername().equals(authData.username())) {
                throw new AlreadyTakenException();
            }
        } else {
            throw new BadRequestException();
        }

        gameDAO.updateGame(gameID, authData.username(), playerColor);
    }

    public String leaveGame(String authToken, int gameID) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        String username = authData.username();
        GameData game = gameDAO.getGame(gameID);
        ChessGame.TeamColor playerColor;

        if (Objects.equals(game.whiteUsername(), username)) {
            playerColor = ChessGame.TeamColor.WHITE;
        } else if (Objects.equals(game.blackUsername(), username)) {
            playerColor = ChessGame.TeamColor.BLACK;
        } else {
            throw new BadRequestException();
        }

        gameDAO.updateGame(gameID, null, playerColor);
        return username;
    }

    public MoveResult makeMove(String authToken, int gameID, ChessMove move) throws DataAccessException, ServiceException {
        PlayerInfo playerInfo = getPlayerInfo(authToken, gameID);

        ChessGame.TeamColor moveTeamColor;
        ChessGame.TeamColor postMoveTeamColor;

        if (playerInfo.role() == PlayerInfo.Role.OBSERVER) {
            throw new BadRequestException("Observers can not move a chess piece");
        } else if (playerInfo.role() == PlayerInfo.Role.WHITE) {
            moveTeamColor = ChessGame.TeamColor.WHITE;
            postMoveTeamColor = ChessGame.TeamColor.BLACK;
        } else {
            moveTeamColor = ChessGame.TeamColor.BLACK;
            postMoveTeamColor = ChessGame.TeamColor.WHITE;
        }

        GameData gameData = playerInfo.gameData();
        ChessGame game = gameData.chessGame();

        if (game.isGameOver()) {
            throw new BadRequestException("Game is over");
        }

        if (game.getTeamTurn() != moveTeamColor) {
            throw new BadRequestException("Cannot move on your opponents turn");
        }

        try {
            game.makeMove(move);
        } catch (InvalidMoveException ex) {
            throw new BadRequestException("That is not a valid move");
        }

        String status;
        String postMoveUsername;

        if (postMoveTeamColor == ChessGame.TeamColor.WHITE) {
            if (gameData.whiteUsername() != null) {
                postMoveUsername = gameData.whiteUsername();
            } else {
                postMoveUsername = "white";
            }
        } else {
            if (gameData.blackUsername() != null) {
                postMoveUsername = gameData.blackUsername();
            } else {
                postMoveUsername = "black";
            }
        }

        if (game.isInCheckmate(postMoveTeamColor)) {
            game.setGameOverToTrue();
            status = "Game over! " + postMoveUsername + " is in checkmate.";
        } else if (game.isInStalemate(postMoveTeamColor)) {
            game.setGameOverToTrue();
            status = "Game over! The game ended in a stalemate.";
        } else if (game.isInCheck(postMoveTeamColor)) {
            status = postMoveUsername + " is in check!";
        } else {
            status = null;
        }

        gameDAO.updateGameState(gameID, game);

        return new MoveResult(playerInfo.username(), game, move, status);
    }

    public String resign(String authToken, int gameID) throws ServiceException, DataAccessException {
        PlayerInfo playerInfo = getPlayerInfo(authToken, gameID);

        if (playerInfo.role() == PlayerInfo.Role.OBSERVER) {
            throw new BadRequestException("Observers cannot resign");
        }

        GameData gameData = playerInfo.gameData();
        ChessGame game = gameData.chessGame();

        if (game.isGameOver()) {
            throw new BadRequestException("Game is already over");
        }

        game.setGameOverToTrue();
        gameDAO.updateGameState(gameID, game);

        return playerInfo.username();
    }

    private PlayerInfo getPlayerInfo(String authToken, int gameID) throws DataAccessException, ServiceException {
        if (authToken == null) {
            throw new UnauthorizedException();
        }

        AuthData authData = authDAO.getAuth(authToken);

        if (authData == null) {
            throw new UnauthorizedException();
        }

        GameData gameData = gameDAO.getGame(gameID);

        if (gameData == null) {
            throw new BadRequestException();
        }

        String username = authData.username();
        PlayerInfo.Role role;

        if (Objects.equals(gameData.whiteUsername(), username)) {
            role = PlayerInfo.Role.WHITE;
        } else if (Objects.equals(gameData.blackUsername(), username)) {
            role = PlayerInfo.Role.BLACK;
        } else {
            role = PlayerInfo.Role.OBSERVER;
        }

        return new PlayerInfo(username, gameData, role);
    }
}
