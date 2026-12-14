package com.nguyenquyen.ticketpro.ddd.application.service.ticket;


import com.nguyenquyen.ticketpro.ddd.application.model.TicketDetailDTO;

public interface TicketDetailAppService {

    TicketDetailDTO getTicketDetailById(Long ticketId, Long version); // should convert to TickDetailDTO by Application Module
}
