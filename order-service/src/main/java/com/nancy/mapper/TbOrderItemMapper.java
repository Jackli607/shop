package com.nancy.mapper;

import com.nancy.pojo.TbOrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TbOrderItemMapper {
    int deleteByPrimaryKey(Long id);
    int insert(TbOrderItem record);
    int insertSelective(TbOrderItem record);
    TbOrderItem selectByPrimaryKey(Long id);
    int updateByPrimaryKeySelective(TbOrderItem record);
    int updateByPrimaryKey(TbOrderItem record);
    int batchInsert(@Param("list") List<TbOrderItem> list);
}
