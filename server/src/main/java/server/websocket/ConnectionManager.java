package server.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;

public class ConnectionManager {
    private final Map<Integer, Set<Session>> connections = new ConcurrentHashMap<>();

    public void add(Integer gameID, Session session) {
        connections.computeIfAbsent(gameID, id -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void remove(Integer gameID, Session session) {
        connections.computeIfPresent(gameID, (id, sessions) -> {
          sessions.remove(session);
            return sessions.isEmpty() ? null : sessions;
        });
    }

    public void remove(Session session) {
        for (Integer gameID : connections.keySet()) {
            remove(gameID, session);
        }
    }

    public void sendToOne(Session session, ServerMessage message) {
        String msg = message.toJson();
        synchronized (session) {
            if (!session.isOpen()) {
                return;
            }
            try {
                session.getRemote().sendString(msg);
            } catch (IOException ex) {
                remove(session);
            }
        }
    }

    public void broadcast(Integer gameID, Session excludeSession, ServerMessage serverMessage) {
        Set<Session> sessions = connections.get(gameID);
        if (sessions == null) {
            return;
        }

        String msg = serverMessage.toJson();
        for (Session session : sessions) {
            if (session.equals(excludeSession)) {
                continue;
            }
            synchronized (session) {
                if (!session.isOpen()) {
                    continue;
                }
                try {
                    session.getRemote().sendString(msg);
                } catch (IOException ex) {
                    remove(gameID, session);
                }
            }
        }
    }
}
