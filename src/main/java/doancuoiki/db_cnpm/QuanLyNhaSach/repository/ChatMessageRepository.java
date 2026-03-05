package doancuoiki.db_cnpm.QuanLyNhaSach.repository;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ChatMessage;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByChatRoomOrderByCreatedAtAsc(ChatRoom chatRoom);

    @Query("SELECT cm FROM ChatMessage cm WHERE cm.chatRoom.id = :roomId ORDER BY cm.createdAt ASC")
    List<ChatMessage> findByChatRoomId(@Param("roomId") Long roomId);

    @Modifying
    @Query("UPDATE ChatMessage cm SET cm.isRead = true WHERE cm.chatRoom.id = :roomId AND cm.senderType = :senderType AND cm.isRead = false")
    void markMessagesAsRead(@Param("roomId") Long roomId, @Param("senderType") String senderType);

    @Query("SELECT COUNT(cm) FROM ChatMessage cm WHERE cm.chatRoom.id = :roomId AND cm.senderType = :senderType AND cm.isRead = false")
    Long countUnreadMessages(@Param("roomId") Long roomId, @Param("senderType") String senderType);
}

