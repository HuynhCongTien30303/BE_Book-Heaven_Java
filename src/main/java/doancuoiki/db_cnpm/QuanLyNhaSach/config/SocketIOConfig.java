package doancuoiki.db_cnpm.QuanLyNhaSach.config;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.Configuration;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class SocketIOConfig {

    @Value("${socket.host:0.0.0.0}")
    private String host;

    @Value("${socket.port:9092}")
    private Integer port;

    @Bean
    public SocketIOServer socketIOServer() {
        Configuration config = new Configuration();
        config.setHostname(host);
        config.setPort(port);

        // CORS configuration
        config.setOrigin("*");

        // Configure Jackson to handle Java 8 date/time by passing JavaTimeModule
        config.setJsonSupport(new com.corundumstudio.socketio.protocol.JacksonJsonSupport(new JavaTimeModule()));

        // Other configurations
        config.setMaxFramePayloadLength(1024 * 1024);
        config.setMaxHttpContentLength(1024 * 1024);

        // Ping settings
        config.setPingInterval(25000);
        config.setPingTimeout(60000);

        config.getSocketConfig().setReuseAddress(true);

        return new SocketIOServer(config);
    }
}
