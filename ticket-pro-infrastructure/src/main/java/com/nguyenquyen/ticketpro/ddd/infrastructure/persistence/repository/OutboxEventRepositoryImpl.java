package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OutboxEvent;
import com.nguyenquyen.ticketpro.ddd.domain.repository.OutboxEventRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.OutboxEventJPAMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@Slf4j
@RequiredArgsConstructor
public class OutboxEventRepositoryImpl implements OutboxEventRepository {

    private final OutboxEventJPAMapper outboxEventJPAMapper;

    @Override
    public void save(OutboxEvent event) {
        outboxEventJPAMapper.save(event);
    }

    @Override
    public List<OutboxEvent> findPendingBatch(int limit) {
        return outboxEventJPAMapper.findPending(PageRequest.of(0, limit));
    }

    @Override
    @Transactional
    public void markPublished(Long id, LocalDateTime publishedAt) {
        outboxEventJPAMapper.markPublishedById(id, publishedAt);
    }

    @Override
    @Transactional
    public void markPublishedBatch(List<Long> ids, LocalDateTime publishedAt) {
        outboxEventJPAMapper.markPublishedByIds(ids, publishedAt);
    }
}