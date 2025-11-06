package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Email Notifier Tests")
class EmailNotifierTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private TemplateEngine templateEngine;

    @InjectMocks
    private EmailNotifier notifier;

    @Test
    @DisplayName("Should process email templates correctly")
    void shouldProcessEmailTemplatesCorrectly() throws Exception {
        // Given
        Feedback feedback = Feedback.builder()
                .id(1L)
                .userEmail("user@example.com")
                .message("Great service!")
                .urgent(true)
                .rating(5)
                .build();

        when(templateEngine.process(eq("email/admin-notification"), any(Context.class)))
                .thenReturn("<html>Admin template</html>");
        when(templateEngine.process(eq("email/thank-you"), any(Context.class)))
                .thenReturn("<html>Thank you template</html>");

        // When
        notifier.notify(feedback);

        // Then
        verify(templateEngine, times(2)).process(anyString(), any(Context.class));
        verify(mailSender, times(2)).send(any(MimeMessage.class));
    }
}