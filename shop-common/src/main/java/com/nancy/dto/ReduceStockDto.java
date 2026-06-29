package com.nancy.dto;

/**
 * 扣减库存参数
 */
public class ReduceStockDto {
    private Long id;    // SKU ID（tb_item.id）
    private Integer num; // 扣减数量

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getNum() { return num; }
    public void setNum(Integer num) { this.num = num; }
}
