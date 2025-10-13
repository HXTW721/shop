package com.shopping.controller;


import com.shopping.dto.Result;
import com.shopping.entity.Product;
import com.shopping.service.IProductService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Resource
    private IProductService productService;


    //新增商品
    @PostMapping
    public Result postProduct(@RequestBody Product product){
        return productService.postProduct(product);
    }
    //删除商品
    @DeleteMapping("/{id}")
    public Result deleteProduct(@PathVariable("id") Long id){
        return productService.deleteProduct(id);
    }
    //根据商品ID查询商品展示图片
    @GetMapping("/image/{productId}")
    public Result getImage(@PathVariable("productId") Long id){
        return productService.getImage(id);
    }

    //根据ID更新商品库存
    @PutMapping("/inner/update-inventory")
    public Result updateInventory(@RequestParam("productId") Long id,
                                  @RequestParam("inventory") Integer inventory){
        return productService.updateInventory(id,inventory);
    }

    //获取商品库存
    @GetMapping("/inner/get-inventory")
    public Integer getInventory(@RequestParam("productId") Long id){
        return productService.getInventory(id);
    }

    //根据ID查询商品信息
    @GetMapping("/query-by-id")
    public Result queryById(@RequestParam("id") Long id){
        return productService.queryById(id);
    }

    //分页查询商品信息
    @GetMapping("/query-by-page")
    public Result queryByPage(@RequestParam("page") Integer page){
        System.out.println(page);
        return productService.queryByPage(page);
    }

    //修改商品信息
    @PutMapping("/update-by-id")
    public Result updateProduct(@RequestBody Product product){
        return productService.updateProduct(product);
    }





}
