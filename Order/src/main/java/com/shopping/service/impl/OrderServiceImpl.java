package com.shopping.service.impl;


import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shopping.dto.Result;
import com.shopping.dto.UserDTO;
import com.shopping.entity.Order;
import com.shopping.entity.OrderDetail;
import com.shopping.mapper.OrderMapper;
import com.shopping.service.IInventory;
import com.shopping.service.IOrderDetailService;
import com.shopping.service.IOrderService;
import com.shopping.utils.UserHolder;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;



import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private IInventory inventory;
    @Resource
    private IOrderDetailService orderDetailService;

    //创建订单
    @Override
    public Result create(Long productId, Integer amount) {
        Order order = new Order();
        OrderDetail orderDetail = new OrderDetail();

        //用户id
        //Long userId = UserHolder.getUser().getId();
        Long userId = 3L;


        int inventorySum = inventory.getInventory(productId);
        if (inventorySum == 0){
            return Result.fail("商品已无库存");
        }

        System.out.println("当前库存为："+inventorySum);

        if (amount > inventorySum){
            return Result.fail("库存不足");
        }

        //用户id
        order.setUserId(userId.toString());


        //订单时间
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now();

        order.setCreateTime(start);
        order.setUpdateTime(end);
        orderDetail.setCreateTime(start);
        orderDetail.setUpdateTime(end);

        //商品数量
        orderDetail.setAmount(amount);

        orderDetail.setValid(0);
        order.setValid(0);

        //订单id
        Long timestampInMilliseconds = System.currentTimeMillis();
        order.setOrderId(timestampInMilliseconds.toString()+userId);

        orderDetail.setOrderId(order.getOrderId());

        //商品id
        orderDetail.setProductId(productId.toString());



        //保存订单
        boolean isSuccess = save(order);

        if (!isSuccess){
            return Result.fail("创建订单失败");
        }

        boolean isSuccessDetail = orderDetailService.saveOrderDetail(orderDetail);
        if (!isSuccessDetail){
            removeById(order);
            return Result.fail("创建商品订单失败");
        }

        int updateInventory = inventorySum - amount;
        Result result = inventory.updateInventory(productId, updateInventory);
        if (!result.getSuccess()){
            removeById(order);
            orderDetailService.removeOrderDetail(orderDetail);
            return Result.fail("库存更新失败");
        }


        return Result.ok("订单创建成功，请尽快支付");
    }

    //支付订单
    @Override
    public Result pay(Long id) {
        Order order = getById(id);
        order.setValid(1);
        order.setUpdateTime(LocalDateTime.now());
        updateById(order);
        orderDetailService.updateOrderDetail(id);

        return Result.ok("支付成功");
    }

    //取消订单
    @Override
    public Result deletePay(Long id) {
        boolean isSuccess = removeById(id);
        if (!isSuccess){
            return Result.fail("取消失败");
        }
        orderDetailService.deleteOrderDetail(id);


        return Result.ok("取消成功");
    }
    //分页查询
    @Override
    public Result queryByPage(Integer page) {

        UserDTO user = UserHolder.getUser();
        Long userId = 0L;
        if (user==null){
            userId = 3L;
        }else {
            userId = user.getId();
        }
        // 创建分页对象，每页10条
        Page<Order> orderInfo = new Page<>(page, 10);

        // 创建查询条件，只查询有效商品
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);


        // 执行分页查询
        IPage<Order> orderPage = page(orderInfo, queryWrapper);

        // 获取分页数据
        List<Order> records = orderPage.getRecords();
        long total = orderPage.getTotal();

        // 构建返回结果
        return Result.ok(records,total);
    }


}
