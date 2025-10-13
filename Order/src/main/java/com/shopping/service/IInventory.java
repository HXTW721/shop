package com.shopping.service;


import com.shopping.dto.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product")
public interface IInventory {

    @GetMapping("/product/inner/get-inventory")
    Integer getInventory(@RequestParam("productId") Long productId);

    @PutMapping("/product/inner/update-inventory")
    Result updateInventory(@RequestParam("productId") Long id, @RequestParam("inventory") Integer inventory);

}


