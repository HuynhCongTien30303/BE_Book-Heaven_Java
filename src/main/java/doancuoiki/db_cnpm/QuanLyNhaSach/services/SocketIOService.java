package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.listener.ConnectListener;
import com.corundumstudio.socketio.listener.DisconnectListener;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqSendMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class SocketIOService implements CommandLineRunner {

    private final SocketIOServer server;
    private final ChatService chatService;

    // Store connected clients by userId
    private final Map<String, SocketIOClient> connectedClients = new ConcurrentHashMap<>();

    @Override
    public void run(String... args) throws Exception {
        server.addConnectListener(onConnected());
        server.addDisconnectListener(onDisconnected());

        // Listen for join room event
        server.addEventListener("join_room", Map.class, (client, data, ackSender) -> {
            String roomId = data.get("roomId").toString();
            String userId = data.get("userId").toString();

            client.joinRoom(roomId);
            connectedClients.put(userId, client);

            log.info("User {} joined room {}", userId, roomId);

            // Notify others in room
            server.getRoomOperations(roomId).sendEvent("user_joined",
                Map.of("userId", userId, "roomId", roomId));
        });

        // Listen for leave room event
        server.addEventListener("leave_room", Map.class, (client, data, ackSender) -> {
            String roomId = data.get("roomId").toString();
            String userId = data.get("userId").toString();

            client.leaveRoom(roomId);

            log.info("User {} left room {}", userId, roomId);

            server.getRoomOperations(roomId).sendEvent("user_left",
                Map.of("userId", userId, "roomId", roomId));
        });

        // Listen for send message event
        server.addEventListener("send_message", ReqSendMessage.class, (client, data, ackSender) -> {
            try {
                // Save message to database
                ResChatMessage message = chatService.sendMessage(data);

                // Broadcast to room
                String roomId = String.valueOf(data.getRoomId());
                server.getRoomOperations(roomId).sendEvent("new_message", message);

                // Send notification to employee/admin if customer sent message
                if ("CUSTOMER".equals(data.getSenderType())) {
                    server.getBroadcastOperations().sendEvent("new_customer_message", message);
                }

                log.info("Message sent in room {}: {}", roomId, data.getMessage());

            } catch (Exception e) {
                log.error("Error sending message: ", e);
                client.sendEvent("error", Map.of("message", "Failed to send message"));
            }
        });

        // Listen for typing event
        server.addEventListener("typing", Map.class, (client, data, ackSender) -> {
            String roomId = data.get("roomId").toString();
            String userId = data.get("userId").toString();
            String userName = data.get("userName").toString();

            server.getRoomOperations(roomId).sendEvent("user_typing",
                Map.of("userId", userId, "userName", userName));
        });

        // Listen for stop typing event
        server.addEventListener("stop_typing", Map.class, (client, data, ackSender) -> {
            String roomId = data.get("roomId").toString();
            String userId = data.get("userId").toString();

            server.getRoomOperations(roomId).sendEvent("user_stop_typing",
                Map.of("userId", userId));
        });

        // Listen for mark as read event
        server.addEventListener("mark_as_read", Map.class, (client, data, ackSender) -> {
            try {
                Long roomId = Long.valueOf(data.get("roomId").toString());
                String senderType = data.get("senderType").toString();

                chatService.markMessagesAsRead(roomId, senderType);

                server.getRoomOperations(String.valueOf(roomId)).sendEvent("messages_read",
                    Map.of("roomId", roomId, "senderType", senderType));

            } catch (Exception e) {
                log.error("Error marking messages as read: ", e);
            }
        });

        server.start();
        log.info("Socket.IO server started on port: {}", server.getConfiguration().getPort());
    }

    private ConnectListener onConnected() {
        return client -> {
            String userId = client.getHandshakeData().getSingleUrlParam("userId");
            if (userId != null) {
                connectedClients.put(userId, client);
                log.info("Socket ID[{}] - User[{}] Connected to socket",
                    client.getSessionId().toString(), userId);
            }
        };
    }

    private DisconnectListener onDisconnected() {
        return client -> {
            String userId = client.getHandshakeData().getSingleUrlParam("userId");
            if (userId != null) {
                connectedClients.remove(userId);
                log.info("Socket ID[{}] - User[{}] Disconnected from socket",
                    client.getSessionId().toString(), userId);
            }
        };
    }

    public void sendEventToUser(String userId, String eventName, Object data) {
        SocketIOClient client = connectedClients.get(userId);
        if (client != null) {
            client.sendEvent(eventName, data);
        }
    }

    public void sendEventToRoom(String roomId, String eventName, Object data) {
        server.getRoomOperations(roomId).sendEvent(eventName, data);
    }

    public void broadcastEvent(String eventName, Object data) {
        server.getBroadcastOperations().sendEvent(eventName, data);
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.stop();
            log.info("Socket.IO server stopped");
        }
    }
}
