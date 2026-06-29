package com.nancy.mapper;

import com.nancy.pojo.TbOrder;
import org.apache.ibatis.annotations.Param;

public interface TbOrderMapper {
    int deleteByPrimaryKey(Long orderId);
    int insert(TbOrder record);
    int insertSelective(TbOrder record);
    TbOrder selectByPrimaryKey(Long orderId);
    int updateByPrimaryKeySelective(TbOrder record);
    int updateByPrimaryKey(TbOrder record);
    int updateStatusByPrimaryKey(@Param("orderId") Long orderId, @Param("status") String status);
}
