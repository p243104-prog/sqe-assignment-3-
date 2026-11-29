package com.voyara.travel.service;

import com.voyara.travel.entity.Notification;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repo;

    public NotificationService(NotificationRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void notify(User user, String title, String message, String link) {
        if (user == null) {
            return;
        }
        Notification n = new Notification();
        n.setUser(user);
        n.setTitle(title);
        n.setMessage(message);
        n.setLink(link);
        repo.save(n);
    }

    @Transactional(readOnly = true)
    public List<Notification> recent(User user) {
        return repo.findTop8ByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public long unreadCount(User user) {
        return repo.countByUserIdAndReadFalse(user.getId());
    }

    @Transactional
    public void markAllRead(User user) {
        List<Notification> unread = repo.findByUserIdAndReadFalse(user.getId());
        for (Notification n : unread) {
            n.setRead(true);
        }
        repo.saveAll(unread);
    }
}
