package model;

import chess.ChessGame;

public record PlayerInfo(String username, ChessGame game, Role role) {
    public enum Role { WHITE, BLACK, OBSERVER }
}
