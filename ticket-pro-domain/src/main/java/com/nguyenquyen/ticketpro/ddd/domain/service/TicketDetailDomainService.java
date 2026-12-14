package com.nguyenquyen.ticketpro.ddd.domain.service;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.TicketDetail;

public interface TicketDetailDomainService {

    TicketDetail getTicketDetailById(Long ticketId);
}
