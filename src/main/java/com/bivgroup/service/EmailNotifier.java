package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailNotifier {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.notification.admin-email:admin@company.com}")
    private String adminEmail;

    @Value("${app.notification.enabled:true}")
    private boolean notificationsEnabled;

    public void notify(Feedback feedback) {
        if (!notificationsEnabled) {
            log.debug("Notifications are disabled");
            return;
        }

        try {
            if (shouldNotifyAdmin(feedback)) {
                sendAdminNotification(feedback);
            }
            if (shouldThankUser(feedback)) {
                sendThankYouEmail(feedback);
            }
        } catch (Exception e) {
            log.error("Failed to send notifications for feedback ID: {}", feedback.getId(), e);
        }
    }

    private boolean shouldNotifyAdmin(Feedback feedback) {
        return feedback.getUrgent() ||
                (feedback.getRating() != null && feedback.getRating() < 3);
    }

    private boolean shouldThankUser(Feedback feedback) {
        return feedback.getRating() != null && feedback.getRating() == 5;
    }

    private void sendAdminNotification(Feedback feedback) throws MessagingException {
        Context context = createAdminEmailContext(feedback);
        String htmlContent = templateEngine.process("email/admin-notification", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(adminEmail);
        helper.setSubject(createAdminSubject(feedback));
        helper.setText(htmlContent, true);

        mailSender.send(message);
        log.info("Admin notification sent for feedback ID: {}", feedback.getId());
    }

    private void sendThankYouEmail(Feedback feedback) throws MessagingException {
        Context context = createThankYouEmailContext(feedback);
        String htmlContent = templateEngine.process("email/thank-you", context);

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(feedback.getUserEmail());
        helper.setSubject("Thank you for your feedback! ★★★★★");
        helper.setText(htmlContent, true);

        mailSender.send(message);
        log.info("Thank you email sent to: {}", feedback.getUserEmail());
    }

    private Context createAdminEmailContext(Feedback feedback) {
        Context context = new Context();
        context.setVariable("id", feedback.getId());
        context.setVariable("userEmail", feedback.getUserEmail());
        context.setVariable("message", feedback.getMessage());
        context.setVariable("category", feedback.getCategory());
        context.setVariable("rating", feedback.getRating());
        context.setVariable("urgent", feedback.getUrgent());
        context.setVariable("createdAt", feedback.getCreatedAt());
        return context;
    }

    private Context createThankYouEmailContext(Feedback feedback) {
        Context context = new Context();
        context.setVariable("message", feedback.getMessage());
        return context;
    }

    private String createAdminSubject(Feedback feedback) {
        String urgency = feedback.getUrgent() ? "🚨 URGENT - " : "";
        return String.format("%sNew Feedback from %s", urgency, feedback.getUserEmail());
    }
}
