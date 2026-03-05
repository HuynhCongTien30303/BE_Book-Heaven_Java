package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class FirebaseNotificationService {
    public String sendNotification(
            String deviceToken,
            String shopSchemaId,
            String title,
            String body,
            String event,
            String jsonData) {
        if (FirebaseApp.getApps().isEmpty()) {
            return "Firebase is not initialized. Cannot send notification.";
        }

        try {
//            Notification notification = Notification.builder()
//                    .setTitle(title)
//                    .setBody(body)
//                    .build()
            Message message = Message.builder()
                    .setToken(deviceToken)
                    .setNotification(
                            Notification.builder()
                                    .setTitle(title)
                                    .setBody(body)
                                    .build()
                    )
                    .putData("event", event)
                    .putData("jsonData", jsonData)
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            return "SUCCESS: " + response;

        } catch (FirebaseMessagingException e) {
            log.error("Error send firebase notification", e);
            log.error("Device token: " + deviceToken + ", shop schema id: " + shopSchemaId + ", title: " + title + ", body: " + body + ", event: " + event + ", jsonData: " + jsonData);
            if ("NOT_FOUND".equals(e.getMessagingErrorCode().name())
                    || "UNREGISTERED".equals(e.getMessagingErrorCode().name())) {
                return "INVALID_TOKEN: " + e.getMessage();
            }

            return "FAILURE: " + e.getMessage();
        }
    }
}
