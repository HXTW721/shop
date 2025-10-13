package com.shopping.service.impl;


import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shopping.dto.Result;
import com.shopping.entity.Order;
import com.shopping.entity.OrderDetail;
import com.shopping.mapper.OrderDetailMapper;
import com.shopping.mapper.OrderMapper;
import com.shopping.service.IInventory;
import com.shopping.service.IOrderDetailService;
import com.shopping.service.IOrderService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailMapper, OrderDetail> implements IOrderDetailService {


    @Resource
    private IInventory inventory;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    //保存商品订单
    @Override
    public boolean saveOrderDetail(OrderDetail orderDetail) {
        boolean save = save(orderDetail);
        if (save){

            //保存到redis
            String key = "order:"+orderDetail.getOrderId();
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(orderDetail),360L, TimeUnit.MINUTES);

        }

        return save;
    }

    //删除商品订单
    @Override
    public void removeOrderDetail(OrderDetail orderDetail) {
        removeById(orderDetail);
    }

    //取消商品订单
    @Override
    public void deleteOrderDetail(Long id) {
        OrderDetail orderDetail = query().eq("order_id", id).one();
        int deleteInventory = orderDetail.getAmount();
        String productId = orderDetail.getProductId();

        int inventorySum = inventory.getInventory(Long.valueOf(productId));

        int updateInventory = inventorySum+deleteInventory;

        inventory.updateInventory(Long.valueOf(productId), updateInventory);

        removeById(orderDetail);
        //删除到redis
        String key = "order:"+orderDetail.getOrderId();
        stringRedisTemplate.delete(key);


    }

    //查询商品订单
    @Override
    public Result queryById(Long id) {
        //先在redis查询
        String key = "order:"+id;
        String orderJson = stringRedisTemplate.opsForValue().get(key);

        if (StrUtil.isNotBlank(orderJson)){
            OrderDetail orderDetail = JSONUtil.toBean(orderJson, OrderDetail.class);
            System.out.println("redisOrderDetail");
            return Result.ok(orderDetail);
        }


        //如果redis没有，则查询数据库
        OrderDetail orderDetail = query().eq("order_id", id).one();
        if (orderDetail == null){
            return Result.fail("无订单信息");
        }


        return Result.ok(orderDetail);
    }

    //商品支付，更新商品订单
    @Override
    public void updateOrderDetail(Long id) {
        OrderDetail orderDetail = query().eq("order_id", id).one();

        orderDetail.setValid(1);
        orderDetail.setUpdateTime(LocalDateTime.now());
        updateById(orderDetail);
        //更新到redis
        String key = "order:"+orderDetail.getOrderId();
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(orderDetail),360L, TimeUnit.MINUTES);


    }

}
