package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResNotificationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.NotificationService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@AllArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;


    @GetMapping
    public ResponseEntity<ApiResponse<List<ResNotificationDTO>>> getAllNotifications(){
        List<ResNotificationDTO> notifications = notificationService.getAllNotifications();
        ApiResponse<List<ResNotificationDTO>> apiResponse = new ApiResponse<>();
        apiResponse.setData(notifications);
        apiResponse.setMessage("Fetch all notifications successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/seen/{id}")
    public ResponseEntity<ApiResponse<ResNotificationDTO>> seenNotification(@PathVariable("id") Long notificationId){
        ResNotificationDTO notificationDTO = notificationService.seenNotification(notificationId);
        ApiResponse<ResNotificationDTO> apiResponse = new ApiResponse<>();
        apiResponse.setData(notificationDTO);
        apiResponse.setMessage("Notification marked as seen successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/seen-all")
    public ResponseEntity<ApiResponse<Void>> seenAllNotifications() {
        notificationService.seenAllNotifications();
        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setMessage("All Notifications marked as seen successfully");
        apiResponse.setStatus(HttpStatus.OK.value());
        return ResponseEntity.ok(apiResponse);
    }
}
