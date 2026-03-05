package doancuoiki.db_cnpm.QuanLyNhaSach.mapper;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Notification;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResNotificationDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    ResNotificationDTO toDto(Notification notification);

    List<ResNotificationDTO> toDtoList(List<Notification> notifications);
}
