package com.shopping.entity;

import com.baomidou.mybatisplus.annotation.*;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * Product 实体类
 */
@Data
@TableName("product")
public class Product {

    /**
     * 商品ID（主键）
     */
    @TableId(value = "product_id", type = IdType.AUTO)
    private String productId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 库存数量
     */
    private Integer inventory;

    /**
     * 商品价格
     */
    private Float price;

    /**
     * 图片（二进制数据）
     */
    private String image;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 是否有效（1-有效，0-无效）
     */
    private Integer valid = 1;
}
