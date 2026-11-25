package model;

import chess.ChessGame;

public record PlayerInfo(String username, ChessGame game, ChessGame.TeamColor team) {
}
