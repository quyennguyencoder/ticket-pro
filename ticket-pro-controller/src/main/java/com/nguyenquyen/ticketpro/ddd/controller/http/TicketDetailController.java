package com.nguyenquyen.ticketpro.ddd.controller.http;


import com.nguyenquyen.ticketpro.ddd.application.model.TicketDetailDTO;
import com.nguyenquyen.ticketpro.ddd.application.service.ticket.TicketDetailAppService;
import com.nguyenquyen.ticketpro.ddd.controller.model.enums.ResultUtil;
import com.nguyenquyen.ticketpro.ddd.controller.model.vo.ResultMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ticket")
@Slf4j
@RequiredArgsConstructor
public class TicketDetailController {

    private final TicketDetailAppService ticketDetailAppService;

    @GetMapping("/{ticketId}/detail/{detailId}")
    public ResultMessage<TicketDetailDTO> getTicketDetail(
            @PathVariable("ticketId") Long ticketId,
            @PathVariable("detailId") Long detailId,
            @RequestParam(name = "version", required = false) Long version
    ) {
        return ResultUtil.data(ticketDetailAppService.getTicketDetailById(detailId, version));
    }
}
