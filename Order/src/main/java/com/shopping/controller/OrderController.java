package com.shopping.controller;


import com.shopping.dto.Result;
import com.shopping.service.IOrderDetailService;
import com.shopping.service.IOrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private IOrderService orderService;
    @Resource
    private IOrderDetailService orderDetailService;

    //创建订单
    @PostMapping("/create")
    public Result create(@RequestParam("productId") Long productId,
                         @RequestParam("amount") Integer amount){

        return orderService.create(productId,amount);
    }

    //支付订单
    @PutMapping("/pay")
    public Result pay(@RequestParam("orderId") Long id){
        return orderService.pay(id);
    }

    //查询订单
    @GetMapping("/query-by-id")
    public Result queryById(@RequestParam("orderId") Long id){
        return orderDetailService.queryById(id);
    }

    //分页查询订单
    @GetMapping("/query-by-page")
    public Result queryByPage(@RequestParam(value = "page", defaultValue = "1") Integer page){
        return orderService.queryByPage(page);
    }

    //取消订单
    @DeleteMapping("/delete-pay")
    public Result deletePay(@RequestParam("orderId") Long id){
        return orderService.deletePay(id);
    }




}
