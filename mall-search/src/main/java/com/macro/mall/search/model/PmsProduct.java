package com.macro.mall.search.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("pms_product")
public class PmsProduct {
    @TableId
    private Long id;
    private String name;
    private Integer price;
    private String description;
    private Integer publishStatus;
}
