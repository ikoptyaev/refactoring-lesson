package com.bivgroup.service;

import com.bivgroup.dto.FeedbackDto;
import com.bivgroup.mapper.FeedbackMapper;
import com.bivgroup.model.*;
import com.bivgroup.repository.FeedbackRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final MailSender mailSender;
    private final FeedbackValidator feedbackValidator;
    private final FeedbackMapper feedbackMapper;
    private final String adminEmail;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            MailSender mailSender,
            FeedbackValidator feedbackValidator,
            FeedbackMapper feedbackMapper,
            @Value("${admin.email:admin@company.com}") String adminEmail
    ) {
        this.feedbackRepository = feedbackRepository;
        this.mailSender = mailSender;
        this.feedbackValidator = feedbackValidator;
        this.feedbackMapper = feedbackMapper;
        this.adminEmail = adminEmail;
    }

    public String processFeedback(FeedbackDto feedbackDto) {

        feedbackValidator.validate(feedbackDto);
        var feedback = feedbackMapper.toFeedback(feedbackDto);

        var savedFeedback = feedbackRepository.save(feedback);

        // Отправка email
        if (savedFeedback.getUrgent() || savedFeedback.getRating() < 3 && savedFeedback.getRating() >= 0) {
            mailSender.send(savedFeedback, adminEmail);
        }

        // Дополнительная бизнес-логика
        if (savedFeedback.getRating() == 5) {
            // Отправка благодарственного письма
            mailSender.sendThanksMail(savedFeedback.getUserEmail());
        }

        return "SUCCESS: Feedback saved with ID: " + savedFeedback.getId();
    }

    public List<FeedbackDto> getAllFeedbacks() {
        var feedbacks = feedbackRepository.findAll();
        var result = new ArrayList<FeedbackDto>();

        for (Feedback feedback : feedbacks) {
            result.add(feedbackMapper.toFeedbackDto(feedback));
        }

        return result;
    }

    public FeedbackDto getFeedbackById(Long id) {
        var feedbackOpt = feedbackRepository.findById(id);
        return feedbackOpt.map(feedbackMapper::toFeedbackDto).orElse(null);
    }

    @Transactional
    public String updateFeedbackStatus(Long id, String status) {
        var feedbackOpt = feedbackRepository.findById(id);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setStatus(status);
            feedbackRepository.save(feedback);
            return "Status updated to: " + status;
        }
        return "Feedback not found";
    }
}
