package com.bivgroup.service;

import com.bivgroup.exception.FeedbackNotFoundException;
import com.bivgroup.model.dto.FeedbackDto;
import com.bivgroup.repository.FeedbackRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class FeedbackService {
    private final FeedbackRepository repository;
    private final FeedbackValidator validator;
    private final FeedbackMapper mapper;
    private final EmailNotifier notifier;

    public Long create(FeedbackDto dto) {
        validator.validate(dto);
        var feedback = repository.save(mapper.toEntity(dto));
        notifier.notify(feedback);
        log.info("Feedback created: {}", feedback.getId());
        return feedback.getId();
    }

    public List<FeedbackDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    public Page<FeedbackDto> findPage(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDto);
    }

    public FeedbackDto findById(Long id) {
        return repository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new FeedbackNotFoundException(id));
    }

    public void updateStatus(Long id, String status) {
        var feedback = repository.findById(id)
                .orElseThrow(() -> new FeedbackNotFoundException(id));
        feedback.setStatus(status);
        repository.save(feedback);
        log.info("Status updated: {} -> {}", id, status);
    }
}
