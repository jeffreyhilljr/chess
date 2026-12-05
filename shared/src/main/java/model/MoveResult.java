package model;

import chess.ChessGame;
import chess.ChessMove;

public record MoveResult(String moveUsername, ChessGame game, ChessMove move, String status) {
}
