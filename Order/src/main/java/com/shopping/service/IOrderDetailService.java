package com.shopping.service;

import com.shopping.dto.Result;
import com.shopping.entity.OrderDetail;

public interface IOrderDetailService {


    boolean saveOrderDetail(OrderDetail orderDetail);

    void removeOrderDetail(OrderDetail orderDetail);

    void deleteOrderDetail(Long id);

    Result queryById(Long id);

    void updateOrderDetail(Long id);
}
