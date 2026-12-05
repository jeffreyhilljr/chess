package model;

import chess.ChessGame;
import chess.ChessMove;

public record MoveResult(ChessGame game, ChessMove move, String status) {
}
