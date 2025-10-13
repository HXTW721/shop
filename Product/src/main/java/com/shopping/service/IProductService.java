package com.shopping.service;

import com.shopping.dto.Result;
import com.shopping.entity.Product;

public interface IProductService {
    Result postProduct(Product product);

    Result deleteProduct(Long id);

    Result queryById(Long id);

    Result updateProduct(Product product);

    Result updateInventory(Long id, Integer inventory);

    Result getImage(Long id);

    Result queryByPage(Integer page);

    Integer getInventory(Long id);
}
