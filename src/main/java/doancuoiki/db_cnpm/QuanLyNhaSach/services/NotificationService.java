package doancuoiki.db_cnpm.QuanLyNhaSach.services;

import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Customer;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Notification;
import doancuoiki.db_cnpm.QuanLyNhaSach.domain.Order;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.request.ReqNotificationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.dto.response.ResNotificationDTO;
import doancuoiki.db_cnpm.QuanLyNhaSach.mapper.NotificationMapper;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.CustomerRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.NotificationRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.repository.OrderRepository;
import doancuoiki.db_cnpm.QuanLyNhaSach.util.error.AppException;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;
    private final NotificationMapper notificationMapper;


    public List<ResNotificationDTO> getAllNotifications() {
        List<Notification> notifications = notificationRepository.findAllByOrderByCreatedAtDesc();
        return notificationMapper.toDtoList(notifications);
    }

    @SneakyThrows
    public ResNotificationDTO createNotification(ReqNotificationDTO req) {
        if(req.getCustomerId() == null){
            throw new AppException("Customer ID is required");
        }
        if(req.getOrderId() == null){
            throw new AppException("Order ID is required");
        }
        Notification notification = new Notification();
        if(StringUtils.isNotBlank(req.getContent()))
            notification.setContent(req.getContent());
        if(StringUtils.isNotBlank(req.getTitle()))
            notification.setTitle(req.getTitle());
        Optional<Customer> customer = customerRepository.findById(req.getCustomerId());
        if(customer.isEmpty())
            throw new AppException("Customer not found with ID: " + req.getCustomerId());
        notification.setCustomer(customer.get());
        Optional<Order> order = orderRepository.findById(req.getOrderId());
        if(order.isEmpty())
            throw new AppException("Order not found with ID: " + req.getOrderId());
        notification.setOrder(order.get());
        notification.setSeen(false);
        if(StringUtils.isNotBlank(req.getType())){
            notification.setType(req.getType());
        }
        notification = notificationRepository.save(notification);
        return notificationMapper.toDto(notification);
    }

    @SneakyThrows
    public ResNotificationDTO seenNotification(Long notificationId) {
        Optional<Notification> notificationOpt = notificationRepository.findById(notificationId);
        if (notificationOpt.isEmpty()) {
            throw new AppException("Notification not found with ID: " + notificationId);
        }
        Notification notification = notificationOpt.get();
        notification.setSeen(true);
        notificationRepository.save(notification);
        return notificationMapper.toDto(notification);
    }

    public void seenAllNotifications() {
        List<Notification> notifications = notificationRepository.findAllBySeenFalse();
        for (Notification notification : notifications) {
            notification.setSeen(true);
        }
        notificationRepository.saveAll(notifications);
    }
}
