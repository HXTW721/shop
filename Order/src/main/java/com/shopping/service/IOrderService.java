package com.shopping.service;

import com.shopping.dto.Result;

public interface IOrderService {
    Result create(Long productId,Integer amount);

    Result pay(Long id);

    Result deletePay(Long id);


    Result queryByPage(Integer page);
}
