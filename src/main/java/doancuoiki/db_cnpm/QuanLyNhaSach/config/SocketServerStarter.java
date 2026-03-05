package doancuoiki.db_cnpm.QuanLyNhaSach.config;

import com.corundumstudio.socketio.SocketIOServer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SocketServerStarter {

//    private final SocketIOServer server;
//
//    @PostConstruct
//    public void start() {
//        server.start();
//        System.out.println("🚀 Socket.IO server started on port " + server.getConfiguration().getPort());
//    }
//
//    @PreDestroy
//    public void stop() {
//        server.stop();
//    }
}
