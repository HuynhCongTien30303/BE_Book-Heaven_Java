# Hệ thống Chat Realtime - Hướng dẫn sử dụng

## 📋 Tổng quan
Hệ thống chat realtime cho phép khách hàng (Customer) chat với nhân viên (Employee) và quản trị viên (Admin) sử dụng Socket.IO.

## 🚀 Cài đặt

### 1. Cấu hình Socket.IO
Socket.IO server đã được cấu hình chạy trên port **9092**. Bạn có thể thay đổi trong `application.properties`:

```properties
socket.host=0.0.0.0
socket.port=9092
```

### 2. Database Schema
Hệ thống sẽ tự động tạo 2 bảng:
- `chat_rooms`: Lưu thông tin phòng chat
- `chat_messages`: Lưu tin nhắn

## 📡 REST API Endpoints

### Chat Room APIs

#### 1. Tạo Chat Room (Customer)
```http
POST /api/v1/chat/rooms
Content-Type: application/json

{
  "customerId": 1,
  "assignedEmployeeId": null  // optional
}
```

#### 2. Lấy tất cả Chat Rooms (Admin/Employee)
```http
GET /api/v1/chat/rooms?status=OPEN,ACTIVE
```

#### 3. Lấy Chat Rooms theo Employee
```http
GET /api/v1/chat/rooms/employee/{employeeId}?status=ACTIVE
```

#### 4. Lấy Chat Room của Customer
```http
GET /api/v1/chat/rooms/customer/{customerId}
```

#### 5. Lấy chi tiết Chat Room
```http
GET /api/v1/chat/rooms/{roomId}
```

#### 6. Gán nhân viên cho Chat Room
```http
PUT /api/v1/chat/rooms/assign
Content-Type: application/json

{
  "roomId": 1,
  "employeeId": 2
}
```

#### 7. Đóng Chat Room
```http
PUT /api/v1/chat/rooms/{roomId}/close
```

#### 8. Đếm số Chat Room đang chờ
```http
GET /api/v1/chat/rooms/count/open
```

### Message APIs

#### 1. Lấy tin nhắn theo Room
```http
GET /api/v1/chat/rooms/{roomId}/messages
```

#### 2. Gửi tin nhắn (REST API backup)
```http
POST /api/v1/chat/messages
Content-Type: application/json

{
  "roomId": 1,
  "message": "Xin chào!",
  "senderType": "CUSTOMER",
  "senderId": 1,
  "senderName": "Nguyễn Văn A",
  "messageType": "TEXT"
}
```

#### 3. Đánh dấu tin nhắn đã đọc
```http
PUT /api/v1/chat/rooms/{roomId}/mark-read?senderType=CUSTOMER
```

## 🔌 Socket.IO Events

### Kết nối
```javascript
const socket = io('http://localhost:9092', {
  query: {
    userId: '123' // ID của user hiện tại
  }
});
```

### Events từ Client → Server

#### 1. Join Room
```javascript
socket.emit('join_room', {
  roomId: '1',
  userId: '123'
});
```

#### 2. Leave Room
```javascript
socket.emit('leave_room', {
  roomId: '1',
  userId: '123'
});
```

#### 3. Send Message
```javascript
socket.emit('send_message', {
  roomId: 1,
  message: 'Xin chào!',
  senderType: 'CUSTOMER', // CUSTOMER, EMPLOYEE, ADMIN
  senderId: 1,
  senderName: 'Nguyễn Văn A',
  messageType: 'TEXT', // TEXT, IMAGE, FILE
  fileUrl: null
});
```

#### 4. Typing
```javascript
socket.emit('typing', {
  roomId: '1',
  userId: '123',
  userName: 'Nguyễn Văn A'
});
```

#### 5. Stop Typing
```javascript
socket.emit('stop_typing', {
  roomId: '1',
  userId: '123'
});
```

#### 6. Mark as Read
```javascript
socket.emit('mark_as_read', {
  roomId: 1,
  senderType: 'CUSTOMER'
});
```

### Events từ Server → Client

#### 1. New Message
```javascript
socket.on('new_message', (message) => {
  console.log('New message:', message);
  // message: { id, chatRoomId, senderType, senderId, senderName, message, ... }
});
```

#### 2. New Customer Message (Broadcast to all employees/admins)
```javascript
socket.on('new_customer_message', (message) => {
  console.log('New customer message:', message);
  // Hiển thị notification cho employee/admin
});
```

#### 3. User Joined
```javascript
socket.on('user_joined', (data) => {
  console.log('User joined:', data);
  // data: { userId, roomId }
});
```

#### 4. User Left
```javascript
socket.on('user_left', (data) => {
  console.log('User left:', data);
});
```

#### 5. User Typing
```javascript
socket.on('user_typing', (data) => {
  console.log('User typing:', data);
  // data: { userId, userName }
});
```

#### 6. User Stop Typing
```javascript
socket.on('user_stop_typing', (data) => {
  console.log('User stop typing:', data);
});
```

#### 7. Messages Read
```javascript
socket.on('messages_read', (data) => {
  console.log('Messages read:', data);
  // data: { roomId, senderType }
});
```

#### 8. Error
```javascript
socket.on('error', (error) => {
  console.error('Socket error:', error);
});
```

## 🎯 Quy trình sử dụng

### Quy trình Customer

1. **Customer khởi tạo chat:**
   ```
   POST /api/v1/chat/rooms
   {
     "customerId": 1
   }
   ```
   → Tạo chat room với status = "OPEN"

2. **Customer kết nối Socket.IO:**
   ```javascript
   const socket = io('http://localhost:9092?userId=customer_1');
   socket.emit('join_room', { roomId: '1', userId: 'customer_1' });
   ```

3. **Customer gửi tin nhắn:**
   ```javascript
   socket.emit('send_message', {
     roomId: 1,
     message: 'Tôi cần hỗ trợ',
     senderType: 'CUSTOMER',
     senderId: 1,
     senderName: 'Nguyễn Văn A'
   });
   ```

4. **Customer nhận tin nhắn:**
   ```javascript
   socket.on('new_message', (message) => {
     // Hiển thị tin nhắn trong UI
   });
   ```

### Quy trình Employee/Admin

1. **Xem danh sách chat đang chờ:**
   ```
   GET /api/v1/chat/rooms?status=OPEN
   ```

2. **Nhận (claim) chat room:**
   ```
   PUT /api/v1/chat/rooms/assign
   {
     "roomId": 1,
     "employeeId": 2
   }
   ```
   → Chat room chuyển sang status = "ACTIVE"

3. **Join room và chat:**
   ```javascript
   socket.emit('join_room', { roomId: '1', userId: 'employee_2' });
   
   socket.emit('send_message', {
     roomId: 1,
     message: 'Xin chào, tôi có thể giúp gì cho bạn?',
     senderType: 'EMPLOYEE',
     senderId: 2,
     senderName: 'Nhân viên A'
   });
   ```

4. **Đóng chat:**
   ```
   PUT /api/v1/chat/rooms/1/close
   ```

## 📊 Chat Room Status

- **OPEN**: Chat mới được tạo, chưa có nhân viên xử lý
- **ACTIVE**: Đang có nhân viên xử lý
- **CLOSED**: Đã đóng chat

## 💡 Lưu ý

1. **Realtime vs REST API:**
   - Sử dụng Socket.IO cho gửi/nhận tin nhắn realtime
   - REST API dùng để quản lý chat rooms và backup

2. **Unread Counter:**
   - `unreadCountCustomer`: Số tin nhắn chưa đọc của customer
   - `unreadCountEmployee`: Số tin nhắn chưa đọc của employee/admin

3. **Sender Type:**
   - `CUSTOMER`: Khách hàng
   - `EMPLOYEE`: Nhân viên
   - `ADMIN`: Quản trị viên

4. **Message Type:**
   - `TEXT`: Tin nhắn văn bản
   - `IMAGE`: Hình ảnh
   - `FILE`: File đính kèm

## 🔒 Security

Bạn nên thêm authentication cho Socket.IO:
```javascript
// Client
const socket = io('http://localhost:9092', {
  query: {
    userId: '123',
    token: 'jwt_token_here'
  }
});
```

Sau đó validate token trong `SocketIOService`.

## 🧪 Test

1. Start application: `mvn spring-boot:run`
2. Socket.IO server sẽ chạy trên port 9092
3. Test với Postman hoặc Socket.IO client

## 📝 Example Frontend (React)

```javascript
import io from 'socket.io-client';

const socket = io('http://localhost:9092?userId=customer_1');

// Join room
socket.emit('join_room', { roomId: '1', userId: 'customer_1' });

// Send message
const sendMessage = (message) => {
  socket.emit('send_message', {
    roomId: 1,
    message: message,
    senderType: 'CUSTOMER',
    senderId: 1,
    senderName: 'User Name'
  });
};

// Listen for messages
socket.on('new_message', (message) => {
  console.log('New message:', message);
  // Update UI
});

// Typing indicator
const handleTyping = () => {
  socket.emit('typing', {
    roomId: '1',
    userId: 'customer_1',
    userName: 'User Name'
  });
};

const handleStopTyping = () => {
  socket.emit('stop_typing', {
    roomId: '1',
    userId: 'customer_1'
  });
};
```

