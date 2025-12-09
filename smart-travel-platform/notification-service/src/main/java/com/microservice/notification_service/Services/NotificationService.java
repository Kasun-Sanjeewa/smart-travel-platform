package com.microservice.notification_service.Services;

import com.microservice.notification_service.DTO.NotificationDTO;
import com.microservice.notification_service.Entity.Notification;
import com.microservice.notification_service.Exception.ResourceNotFoundException;
import com.microservice.notification_service.Repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;

    public NotificationDTO sendNotification(NotificationDTO notificationDTO) {
        Notification notification = mapToEntity(notificationDTO);
        notification.setSentAt(LocalDateTime.now());

        // Log to console to simulate sending email/SMS
        System.out.println("SENDING NOTIFICATION TO USER " + notification.getUserId() + ": " + notification.getMessage());

        Notification savedNotification = notificationRepository.save(notification);
        return mapToDTO(savedNotification);
    }

    public List<NotificationDTO> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Notification not found with id: " + id);
        }
        notificationRepository.deleteById(id);
    }

    // Helper Methods

    private NotificationDTO mapToDTO(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getUserId(),
                notification.getMessage(),
                notification.getSentAt()
        );
    }

    private Notification mapToEntity(NotificationDTO dto) {
        Notification notification = new Notification();
        notification.setUserId(dto.getUserId());
        notification.setMessage(dto.getMessage());
        // sentAt is set during creation
        return notification;
    }
}
