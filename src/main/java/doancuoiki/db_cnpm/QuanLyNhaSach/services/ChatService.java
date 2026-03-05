package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqAssignEmployee;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqSendMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResChatMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResChatRoom;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.*;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final AccountRepository accountRepository;

    /**
     * Tạo chat room từ accountId (tự động xác định customer)
     */
    @Transactional
    public ResChatRoom createChatRoomFromAccount(Long accountId) throws AppException {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AppException("Account không tồn tại"));

        // Chỉ customer mới có thể tạo chat room
        if (account.getCustomer() == null) {
            throw new AppException("Chỉ khách hàng mới có thể khởi tạo chat");
        }

        Customer customer = account.getCustomer();

        // Check if customer already has an open or active chat room
        ChatRoom existingRoom = chatRoomRepository.findByCustomerAndStatus(customer, "ACTIVE")
                .orElse(chatRoomRepository.findByCustomerAndStatus(customer, "OPEN").orElse(null));

        if (existingRoom != null) {
            return convertToResChatRoom(existingRoom, true);
        }

        // Create new chat room
        ChatRoom chatRoom = new ChatRoom();
        chatRoom.setCustomer(customer);
        chatRoom.setStatus("OPEN");

        chatRoom = chatRoomRepository.save(chatRoom);
        return convertToResChatRoom(chatRoom, true);
    }

    /**
     * Lấy chat rooms theo accountId (tự động xác định role)
     */
    public List<ResChatRoom> getChatRoomsByAccount(Long accountId, String status) throws AppException {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AppException("Account không tồn tại"));


        // Nếu là customer
        if (account.getCustomer() != null) {
            List<ChatRoom> chatRooms = chatRoomRepository.findByCustomer(account.getCustomer());
            return chatRooms.stream()
                    .filter(room -> status.contains(room.getStatus()))
                    .map(room -> convertToResChatRoom(room, false))
                    .collect(Collectors.toList());
        }

        // Nếu là employee
        if (account.getEmployee() != null) {
            List<ChatRoom> chatRooms = new ArrayList<>();
            if("OPEN".equals(status)){
                chatRooms = chatRoomRepository.findByStatusInOrderByLastMessageTimeDesc("OPEN");
            } else {
                chatRooms = chatRoomRepository.findByAssignedEmployeeIdAndStatusInOrderByLastMessageTimeDesc(
                        account.getEmployee().getId(), status);
            }
            return chatRooms.stream()
                    .map(room -> convertToResChatRoom(room, false))
                    .collect(Collectors.toList());
        }

        // Nếu là admin, trả về tất cả
        if (account.getRole() != null && "ADMIN".equals(account.getRole().getName())) {
            return getAllChatRooms(status);
        }

        throw new AppException("Account không hợp lệ");
    }

    /**
     * Gán employee cho chat room bằng accountId
     */
    @Transactional
    public ResChatRoom assignEmployeeByAccount(ReqAssignEmployee request) throws AppException {
        ChatRoom chatRoom = chatRoomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new AppException("Chat room không tồn tại"));

        Account employeeAccount = accountRepository.findById(request.getEmployeeAccountId())
                .orElseThrow(() -> new AppException("Employee account không tồn tại"));

        if (employeeAccount.getEmployee() == null) {
            throw new AppException("Account không phải là nhân viên");
        }

        Employee employee = employeeAccount.getEmployee();
        chatRoom.setAssignedEmployee(employee);
        chatRoom.setStatus("ACTIVE");
        chatRoom = chatRoomRepository.save(chatRoom);

        return convertToResChatRoom(chatRoom, true);
    }

    @Transactional
    public ResChatMessage sendMessage(ReqSendMessage request) throws AppException {
        ChatRoom chatRoom = chatRoomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new AppException("Chat room không tồn tại"));

        ChatMessage message = new ChatMessage();
        message.setChatRoom(chatRoom);
        message.setSenderType(request.getSenderType());
        message.setSenderId(request.getSenderId());
        message.setSenderName(request.getSenderName());
        message.setMessage(request.getMessage());
        message.setMessageType(request.getMessageType() != null ? request.getMessageType() : "TEXT");
        message.setFileUrl(request.getFileUrl());
        message.setIsRead(false);

        message = chatMessageRepository.save(message);

        // Update chat room last message
        chatRoom.setLastMessage(request.getMessage());
        chatRoom.setLastMessageTime(Instant.now());

        // Update unread count
        if ("CUSTOMER".equals(request.getSenderType())) {
            chatRoom.setUnreadCountEmployee(chatRoom.getUnreadCountEmployee() + 1);
        } else {
            chatRoom.setUnreadCountCustomer(chatRoom.getUnreadCountCustomer() + 1);
        }

        chatRoomRepository.save(chatRoom);

        return convertToResChatMessage(message);
    }

    public List<ResChatRoom> getAllChatRooms(String status) {
        List<ChatRoom> chatRooms = chatRoomRepository.findByStatusInOrderByLastMessageTimeDesc(status);
        return chatRooms.stream()
                .map(room -> convertToResChatRoom(room, false))
                .collect(Collectors.toList());
    }

    public ResChatRoom getChatRoomById(Long roomId) throws AppException {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new AppException("Chat room không tồn tại"));
        return convertToResChatRoom(chatRoom, true);
    }

    public List<ResChatMessage> getMessagesByRoom(Long roomId) throws AppException {
        if (!chatRoomRepository.existsById(roomId)) {
            throw new AppException("Chat room không tồn tại");
        }

        List<ChatMessage> messages = chatMessageRepository.findByChatRoomId(roomId);
        return messages.stream()
                .map(this::convertToResChatMessage)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markMessagesAsRead(Long roomId, String senderType) throws AppException {
        if (!chatRoomRepository.existsById(roomId)) {
            throw new AppException("Chat room không tồn tại");
        }

        chatMessageRepository.markMessagesAsRead(roomId, senderType);

        // Update unread count in chat room
        ChatRoom chatRoom = chatRoomRepository.findById(roomId).get();
        if ("CUSTOMER".equals(senderType)) {
            chatRoom.setUnreadCountEmployee(0);
        } else {
            chatRoom.setUnreadCountCustomer(0);
        }
        chatRoomRepository.save(chatRoom);
    }

    @Transactional
    public void closeChatRoom(Long roomId) throws AppException {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new AppException("Chat room không tồn tại"));

        chatRoom.setStatus("CLOSED");
        chatRoomRepository.save(chatRoom);
    }

    public Long countOpenRooms() {
        return chatRoomRepository.countOpenRooms();
    }

    // Helper methods
    private ResChatRoom convertToResChatRoom(ChatRoom chatRoom, boolean includeMessages) {
        ResChatRoom response = new ResChatRoom();
        response.setId(chatRoom.getId());
        response.setCustomerId(chatRoom.getCustomer().getId());
        response.setCustomerName(chatRoom.getCustomer().getName());

        // Get customer avatar from account
        if (chatRoom.getCustomer().getAccount() != null) {
            response.setCustomerAvatar(chatRoom.getCustomer().getAccount().getAvatar());
        }

        if (chatRoom.getAssignedEmployee() != null) {
            response.setAssignedEmployeeId(chatRoom.getAssignedEmployee().getId());
            response.setAssignedEmployeeName(chatRoom.getAssignedEmployee().getFullName());
        }

        response.setStatus(chatRoom.getStatus());
        response.setLastMessage(chatRoom.getLastMessage());
        response.setLastMessageTime(chatRoom.getLastMessageTime());
        response.setUnreadCountCustomer(chatRoom.getUnreadCountCustomer());
        response.setUnreadCountEmployee(chatRoom.getUnreadCountEmployee());
        response.setCreatedAt(chatRoom.getCreatedAt());
        response.setUpdatedAt(chatRoom.getUpdatedAt());

        if (includeMessages && chatRoom.getMessages() != null) {
            response.setMessages(chatRoom.getMessages().stream()
                    .map(this::convertToResChatMessage)
                    .collect(Collectors.toList()));
        } else {
            response.setMessages(new ArrayList<>());
        }

        return response;
    }

    private ResChatMessage convertToResChatMessage(ChatMessage message) {
        ResChatMessage response = new ResChatMessage();
        response.setId(message.getId());
        response.setChatRoomId(message.getChatRoom().getId());
        response.setSenderType(message.getSenderType());
        response.setSenderId(message.getSenderId());
        response.setSenderName(message.getSenderName());
        response.setMessage(message.getMessage());
        response.setMessageType(message.getMessageType());
        response.setFileUrl(message.getFileUrl());
        response.setIsRead(message.getIsRead());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }
}

