package com.bivgroup.service;

import com.bivgroup.dto.MailRequest;
import com.bivgroup.mapper.MailRequestMapper;
import com.bivgroup.model.Feedback;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MailSender {

    private final JavaMailSender javaMailSender;
    private final MailRequestMapper mailRequestMapper;

    public void send(Feedback feedback, String recipientEmail) {
        var mailRequest = mailRequestMapper.toMailRequest(
                recipientEmail,
                "URGENT Feedback from: " + feedback.getUserEmail(),
                "<h1>New Feedback</h1>" +
                        "<p><strong>From:</strong> " + feedback.getUserEmail() + "</p>" +
                        "<p><strong>Message:</strong> " + feedback.getMessage() + "</p>" +
                        "<p><strong>Rating:</strong> " + (feedback.getRating() != -1 ? feedback.getRating() : "N/A") + "</p>" +
                        "<p><strong>Urgent:</strong> " + feedback.getUrgent() + "</p>",
                "admin mail"
        );
        sendMessage(mailRequest);
    }

    public void sendThanksMail(String userEmail) {
        var mailRequest = mailRequestMapper.toMailRequest(
                userEmail,
                "Thank you for your feedback!",
                "We appreciate your 5-star rating!",
                "client thanks mail"
        );
        sendMessage(mailRequest);
    }

    protected void sendMessage(MailRequest mailRequest) {
        try {
            var thankYouMessage = javaMailSender.createMimeMessage();
            var thankYouHelper = new MimeMessageHelper(thankYouMessage, true);
            thankYouHelper.setTo(mailRequest.getRecipientEmail());
            thankYouHelper.setSubject(mailRequest.getSubject());
            thankYouHelper.setText(mailRequest.getText(), true);
            javaMailSender.send(thankYouMessage);
        } catch (Exception e) {
            log.error("Failed to send {}: {}", mailRequest.getMailType(), e.getMessage());
        }
    }
}
