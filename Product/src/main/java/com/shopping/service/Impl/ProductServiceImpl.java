package com.shopping.service.Impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.conditions.update.UpdateChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shopping.dto.Result;
import com.shopping.entity.Product;
import com.shopping.mapper.ProductMapper;
import com.shopping.service.IProductService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements IProductService {


    @Resource
    private StringRedisTemplate stringRedisTemplate;

    //新增商品
    @Override
    public Result postProduct(Product product) {
        if (product.getProductName() == null || product.getPrice() == null || product.getInventory() == null){
            return Result.fail("请补全商品信息");
        }


        product.setValid(1);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        boolean isSuccess = save(product);
        if (!isSuccess){
            return Result.fail("新增失败");
        }
        String key = "product:"+product.getProductId();
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(product),360L, TimeUnit.MINUTES);

        return Result.ok("新增成功");
    }

    //删除商品
    @Override
    public Result deleteProduct(Long id) {

        boolean isSuccess = removeById(id);

        if (!isSuccess){
            return Result.fail("删除失败，请稍后再试");
        }
        String key = "product:"+id;
        stringRedisTemplate.delete(key);

        return Result.ok("删除成功");
    }

    //查询商品
    @Override
    public Result queryById(Long id) {
        String key = "product:"+id;
        String productJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(productJson)){
            Product product = JSONUtil.toBean(productJson, Product.class);
            System.out.println("查询商品redis");
            return Result.ok(product);
        }


        Product product = query().eq("product_id", id).one();
        if (product == null){
            return Result.fail("商品不存在");
        }

        return Result.ok(product);
    }

    //更新商品
    @Override
    public Result updateProduct(Product product) {
        String productId = product.getProductId();
        Product product1 = query().eq("product_id", productId).one();
        if (product1==null){
            return Result.fail("商品不存在");
        }
        product.setUpdateTime(LocalDateTime.now());
        product.setCreateTime(product1.getCreateTime());
        boolean isSuccess = update().eq("product_id", productId).update(product);

        if (!isSuccess){
            return Result.fail("商品更新失败");
        }
        String key = "product:"+product.getProductId();
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(product),360L, TimeUnit.MINUTES);

        return Result.ok("商品更新成功");
    }

    //更新商品库存
    @Override
    public Result updateInventory(Long id, Integer inventory) {
        //根据id查找商品存不存在
        Product product = query().eq("product_id", id).one();
        if (product == null){
            return Result.fail("商品不存在");
        }
        //更新库存
        boolean isSuccess = update().set("inventory", inventory).eq("product_id", id).update();
        if (!isSuccess){
            return Result.fail("更新失败");
        }
        product.setInventory(inventory);
        String key = "product:"+product.getProductId();
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(product),360L, TimeUnit.MINUTES);
        return Result.ok("更新成功");
    }

    //获取商品库存
    @Override
    public Integer getInventory(Long id) {
        String key = "product:"+id;
        String productJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(productJson)){
            Product product = JSONUtil.toBean(productJson, Product.class);
            System.out.println("查询库存redis");
            return product.getInventory();
        }
        //根据id查找商品存不存在
        Product product = query().eq("product_id", id).one();
        if (product == null){
            return 0;
        }


        return product.getInventory();
    }

    //查询图片
    @Override
    public Result getImage(Long id) {
        String key = "product:"+id;
        String productJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(productJson)){
            Product product = JSONUtil.toBean(productJson, Product.class);
            System.out.println("查询图片redis");
            return Result.ok(product.getImage());
        }

        String image = query().eq("product_id", id).one().getImage();
        if (image==null){
            return Result.fail("无图片");
        }

        return Result.ok(image);
    }

    //分页查询
    @Override
    public Result queryByPage(Integer page) {
        if (page == null || page < 1) {
            page = 1; // 默认第一页
        }

        // 创建分页对象，每页10条
        Page<Product> pageInfo = new Page<>(page, 10);

        // 创建查询条件，只查询有效商品
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("valid", 1);


        // 执行分页查询
        IPage<Product> productPage = page(pageInfo, queryWrapper);

        // 获取分页数据
        List<Product> records = productPage.getRecords();
        long total = productPage.getTotal();



        // 构建返回结果
        return Result.ok(records,total);
    }


}



