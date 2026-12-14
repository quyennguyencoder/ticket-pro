package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.TicketDetail;
import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketDetailRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.TicketDetailJPAMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
@RequiredArgsConstructor
public class TicketDetailRepositoryImpl implements TicketDetailRepository {

    private final TicketDetailJPAMapper ticketDetailJPAMapper;

    @Override
    public TicketDetail save(TicketDetail ticketDetail) {
        log.info("Saving TicketDetail: {}", ticketDetail.getName());
        return ticketDetailJPAMapper.save(ticketDetail);
    }

    @Override
    public TicketDetail update(TicketDetail ticketDetail) {
        log.info("Updating TicketDetail: {}", ticketDetail.getId());
        return ticketDetailJPAMapper.save(ticketDetail);
    }

    @Override
    public Optional<TicketDetail> findById(Long id) {
        log.info("Finding TicketDetail: {}", id);
        return ticketDetailJPAMapper.findById(id);
    }

    @Override
    public List<TicketDetail> findByActivityId(Long activityId) {
        log.info("Finding TicketDetail by activityId: {}", activityId);
        return ticketDetailJPAMapper.findByActivityId(activityId);
    }

    @Override
    public void updateStatusByActivityId(Long activityId, int status) {
        log.info("Updating status for TicketDetail with activityId: {}, status: {}", activityId, status);
        ticketDetailJPAMapper.updateStatusByActivityId(activityId, status);
    }

    @Override
    public void deleteById(Long id) {
        log.info("Deleting TicketDetail: {}", id);
        ticketDetailJPAMapper.deleteById(id);
    }

    @Override
    public void deleteByActivityId(Long activityId) {
        log.info("Deleting TicketDetail by activityId: {}", activityId);
        ticketDetailJPAMapper.deleteByActivityId(activityId);
    }
}
