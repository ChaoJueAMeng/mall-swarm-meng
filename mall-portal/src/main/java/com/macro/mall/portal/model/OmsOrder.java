package com.macro.mall.portal.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("oms_order")
public class OmsOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private String orderSn;
    private Integer totalAmount;
    /** 0待付款 1已付款 2已取消 */
    private Integer status;
    private Date createTime;
}
