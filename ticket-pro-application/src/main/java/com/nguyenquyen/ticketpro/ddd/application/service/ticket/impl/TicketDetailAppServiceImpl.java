package com.nguyenquyen.ticketpro.ddd.application.service.ticket.impl;

import com.nguyenquyen.ticketpro.ddd.application.mapper.TicketDetailMapper;
import com.nguyenquyen.ticketpro.ddd.application.model.TicketDetailDTO;
import com.nguyenquyen.ticketpro.ddd.application.model.cache.TicketDetailCache;
import com.nguyenquyen.ticketpro.ddd.application.service.ticket.TicketDetailAppService;
import com.nguyenquyen.ticketpro.ddd.application.service.ticket.cache.TicketDetailCacheService;
import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketDetailAppServiceImpl implements TicketDetailAppService {

    private final TicketDetailCacheService ticketDetailCacheService;

    @Override
    @CircuitBreaker(name = "ticketDetail", fallbackMethod = "getTicketDetailFallback")
    public TicketDetailDTO getTicketDetailById(Long ticketId, Long version) {
        TicketDetailCache ticketDetailCache = ticketDetailCacheService.getTicketDetail(ticketId, version);
        if (ticketDetailCache == null || ticketDetailCache.getTicketDetail() == null) {
            throw new AppException(ErrorCode.TICKET_NOT_FOUND);
        }
        return toDto(ticketDetailCache);
    }

    protected TicketDetailDTO getTicketDetailFallback(Long ticketId, Long version, Throwable ex) {
        if (ex instanceof AppException appEx) {
            throw appEx;
        }
        log.warn("CircuitBreaker fallback triggered for ticketDetailId={}: {}", ticketId, ex.getMessage());
        TicketDetailCache localCache = ticketDetailCacheService.getTicketDetailLocalCache(ticketId);
        if (localCache != null && localCache.getTicketDetail() != null) {
            return toDto(localCache);
        }
        throw new AppException(ErrorCode.SYSTEM_ERROR);
    }

    private TicketDetailDTO toDto(TicketDetailCache ticketDetailCache) {
        TicketDetailDTO dto = TicketDetailMapper.toDTO(ticketDetailCache.getTicketDetail());
        dto.setVersion(ticketDetailCache.getVersion());
        return dto;
    }
}
