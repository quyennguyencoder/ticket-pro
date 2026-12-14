package com.nguyenquyen.ticketpro.ddd.application.service.order;



import com.nguyenquyen.ticketpro.ddd.application.model.PagedOrdersDTO;
import com.nguyenquyen.ticketpro.ddd.application.model.OrderDTO;
import com.nguyenquyen.ticketpro.ddd.application.model.response.PlaceOrderResponse;

import java.util.List;

public interface OrderAppService {
    PlaceOrderResponse placeOrderSync(Long userId, Long ticketId, int quantity);
    List<OrderDTO> findAll(String yearMonth, Long userId);
    OrderDTO findByOrderNumber(String orderNumber);
    PagedOrdersDTO findPage(String yearMonth, Long userId, long lastId, int limit);
    boolean cancelOrder(Long userId, String orderNumber);
    boolean systemCancelOrder(String orderNumber, String yearMonth);
    boolean processVnPayIpn(String orderNumber, String yearMonth);

}
