package com.nguyenquyen.ticketpro.ddd.application.service.ticket.impl;

import com.nguyenquyen.ticketpro.ddd.application.model.TicketDetailDTO;
import com.nguyenquyen.ticketpro.ddd.application.model.cache.TicketDetailCache;
import com.nguyenquyen.ticketpro.ddd.application.service.ticket.cache.TicketDetailCacheService;
import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.ticketpro.ddd.domain.model.entity.TicketDetail;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketDetailAppServiceImplTest {

    @Mock
    private TicketDetailCacheService ticketDetailCacheService;

    @InjectMocks
    private TicketDetailAppServiceImpl service;

    @Test
    void getTicketDetailById_returnsDtoWhenFound() {
        TicketDetail entity = new TicketDetail()
                .setId(3L)
                .setName("VIP")
                .setStockAvailable(100)
                .setPriceOriginal(BigDecimal.valueOf(500000))
                .setPriceFlash(BigDecimal.valueOf(100000));
        TicketDetailCache cache = new TicketDetailCache();
        cache.setTicketDetail(entity);
        cache.setVersion(123L);
        when(ticketDetailCacheService.getTicketDetail(3L, 100L)).thenReturn(cache);

        TicketDetailDTO dto = service.getTicketDetailById(3L, 100L);

        assertEquals(3L, dto.getId());
        assertEquals(123L, dto.getVersion());
    }

    @Test
    void getTicketDetailById_throwsNotFoundWhenCacheNull() {
        when(ticketDetailCacheService.getTicketDetail(99L, null)).thenReturn(null);

        AppException ex = assertThrows(AppException.class, () -> service.getTicketDetailById(99L, null));
        assertEquals(ErrorCode.TICKET_NOT_FOUND.getCode(), ex.getCode());
    }

    @Test
    void getTicketDetailFallback_returnsLocalCacheWhenAvailable() {
        TicketDetail entity = new TicketDetail()
                .setId(3L)
                .setName("VIP")
                .setPriceOriginal(BigDecimal.valueOf(500000))
                .setPriceFlash(BigDecimal.valueOf(100000));
        TicketDetailCache local = new TicketDetailCache();
        local.setTicketDetail(entity);
        local.setVersion(55L);
        when(ticketDetailCacheService.getTicketDetailLocalCache(3L)).thenReturn(local);

        TicketDetailDTO dto = service.getTicketDetailFallback(3L, null, new RuntimeException("Redis timeout"));

        assertEquals(3L, dto.getId());
        assertEquals(55L, dto.getVersion());
    }

    @Test
    void getTicketDetailFallback_throwsSystemErrorWhenNoLocalCache() {
        when(ticketDetailCacheService.getTicketDetailLocalCache(3L)).thenReturn(null);

        AppException ex = assertThrows(AppException.class,
                () -> service.getTicketDetailFallback(3L, null, new RuntimeException("DB down")));
        assertEquals(ErrorCode.SYSTEM_ERROR.getCode(), ex.getCode());
    }
}
