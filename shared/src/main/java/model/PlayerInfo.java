package model;

import chess.ChessGame;

public record PlayerInfo(String username, GameData gameData, Role role) {
    public enum Role { WHITE, BLACK, OBSERVER }
}
