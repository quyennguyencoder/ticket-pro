package com.nguyenquyen.ticketpro.ddd.domain.service.impl;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.TicketDetail;
import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketDetailRepository;
import com.nguyenquyen.ticketpro.ddd.domain.service.TicketDetailDomainService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketDetailDomainServiceImpl implements TicketDetailDomainService {

    private final TicketDetailRepository ticketDetailRepository;

    @Override
    public TicketDetail getTicketDetailById(Long ticketId) {
        return ticketDetailRepository.findById(ticketId).orElse(null);
    }
}
