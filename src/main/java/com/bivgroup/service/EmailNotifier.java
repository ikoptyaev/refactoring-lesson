package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotifier {
    private final JavaMailSender mailSender;

    public void notify(Feedback feedback) {
        if (shouldNotifyAdmin(feedback)) {
            sendAdminAlert(feedback);
        }
        if (shouldThankUser(feedback)) {
            sendThankYou(feedback);
        }
    }

    private boolean shouldNotifyAdmin(Feedback feedback) {
        return feedback.getUrgent() || (feedback.getRating() != null && feedback.getRating() < 3);
    }

    private boolean shouldThankUser(Feedback feedback) {
        return feedback.getRating() != null && feedback.getRating() == 5;
    }

    private void sendAdminAlert(Feedback feedback) {
        // упрощенная отправка
    }

    private void sendThankYou(Feedback feedback) {
        // упрощенная отправка
    }
}
