package doancuoiki.db_cnpm.QuanLyNhaSach.controller;

import doancuoiki.db_cnpm.QuanLyNhaSach.dto.ApiResponse;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqAssignEmployee;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqCreateChatRoom;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqSendMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResChatMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResChatRoom;
import doancuoiki.db_cnpm.QuanLyNhaSach.services.ChatService;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * Create or get chat room (Customer khởi tạo chat)
     * POST /api/v1/chat/rooms
     * Body: { "accountId": 1 }
     */
    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<ResChatRoom>> createChatRoom(
            @Valid @RequestBody ReqCreateChatRoom request) throws AppException {
        ResChatRoom chatRoom = chatService.createChatRoomFromAccount(request.getAccountId());
        ApiResponse<ResChatRoom> response = new ApiResponse<>();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("Tạo chat room thành công");
        response.setData(chatRoom);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get my chat rooms (tự động xác định role từ accountId)
     * GET /api/v1/chat/rooms/my-rooms?accountId=1&status=ACTIVE
     */
    @GetMapping("/rooms/my-rooms")
    public ResponseEntity<ApiResponse<List<ResChatRoom>>> getMyChatRooms(
            @RequestParam Long accountId,
            @RequestParam(required = false) String status) throws AppException {
        List<ResChatRoom> chatRooms = chatService.getChatRoomsByAccount(accountId, status);
        ApiResponse<List<ResChatRoom>> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Lấy danh sách chat room thành công");
        response.setData(chatRooms);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all chat rooms (Admin xem tất cả)
     * GET /api/v1/chat/rooms?status=OPEN,ACTIVE
     */
    @GetMapping("/rooms")
    public ResponseEntity<ApiResponse<List<ResChatRoom>>> getAllChatRooms(
            @RequestParam(required = false) String status) {
        List<ResChatRoom> chatRooms = chatService.getAllChatRooms(status);
        ApiResponse<List<ResChatRoom>> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Lấy danh sách chat room thành công");
        response.setData(chatRooms);
        return ResponseEntity.ok(response);
    }

    /**
     * Get chat room detail by ID
     * GET /api/v1/chat/rooms/1
     */
    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<ApiResponse<ResChatRoom>> getChatRoomById(
            @PathVariable Long roomId) throws AppException {
        ResChatRoom chatRoom = chatService.getChatRoomById(roomId);
        ApiResponse<ResChatRoom> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Lấy chi tiết chat room thành công");
        response.setData(chatRoom);
        return ResponseEntity.ok(response);
    }

    /**
     * Get messages by room
     * GET /api/v1/chat/rooms/1/messages
     */
    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ApiResponse<List<ResChatMessage>>> getMessagesByRoom(
            @PathVariable Long roomId) throws AppException {
        List<ResChatMessage> messages = chatService.getMessagesByRoom(roomId);
        ApiResponse<List<ResChatMessage>> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Lấy danh sách tin nhắn thành công");
        response.setData(messages);
        return ResponseEntity.ok(response);
    }

    /**
     * Send message via REST API (backup method, primary is via Socket.IO)
     * POST /api/v1/chat/messages
     */
    @PostMapping("/messages")
    public ResponseEntity<ApiResponse<ResChatMessage>> sendMessage(
            @Valid @RequestBody ReqSendMessage request) throws AppException {
        ResChatMessage message = chatService.sendMessage(request);
        ApiResponse<ResChatMessage> response = new ApiResponse<>();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("Gửi tin nhắn thành công");
        response.setData(message);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Mark messages as read
     * PUT /api/v1/chat/rooms/1/mark-read?senderType=CUSTOMER
     */
    @PutMapping("/rooms/{roomId}/mark-read")
    public ResponseEntity<ApiResponse<Void>> markMessagesAsRead(
            @PathVariable Long roomId,
            @RequestParam String senderType) throws AppException {
        chatService.markMessagesAsRead(roomId, senderType);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Đánh dấu tin nhắn đã đọc thành công");
        return ResponseEntity.ok(response);
    }

    /**
     * Assign employee to chat room (Admin gán nhân viên bằng accountId)
     * PUT /api/v1/chat/rooms/assign
     * Body: { "roomId": 1, "employeeAccountId": 2 }
     */
    @PutMapping("/rooms/assign")
    public ResponseEntity<ApiResponse<ResChatRoom>> assignEmployee(
            @Valid @RequestBody ReqAssignEmployee request) throws AppException {
        ResChatRoom chatRoom = chatService.assignEmployeeByAccount(request);
        ApiResponse<ResChatRoom> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Gán nhân viên thành công");
        response.setData(chatRoom);
        return ResponseEntity.ok(response);
    }

    /**
     * Close chat room
     * PUT /api/v1/chat/rooms/1/close
     */
    @PutMapping("/rooms/{roomId}/close")
    public ResponseEntity<ApiResponse<Void>> closeChatRoom(@PathVariable Long roomId) throws AppException {
        chatService.closeChatRoom(roomId);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Đóng chat room thành công");
        return ResponseEntity.ok(response);
    }

    /**
     * Get count of open rooms (for dashboard)
     * GET /api/v1/chat/rooms/count/open
     */
    @GetMapping("/rooms/count/open")
    public ResponseEntity<ApiResponse<Map<String, Long>>> countOpenRooms() {
        Long count = chatService.countOpenRooms();
        ApiResponse<Map<String, Long>> response = new ApiResponse<>();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Lấy số lượng chat room đang chờ thành công");
        response.setData(Map.of("count", count));
        return ResponseEntity.ok(response);
    }
}
