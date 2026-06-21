package com.nancy.mapper;

import com.nancy.pojo.TbPlatform;
import com.nancy.pojo.TbPlatformExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface TbPlatformMapper {
    int countByExample(TbPlatformExample example);

    int deleteByExample(TbPlatformExample example);

    int deleteByPrimaryKey(Long id);

    int insert(TbPlatform record);

    int insertSelective(TbPlatform record);

    List<TbPlatform> selectByExample(TbPlatformExample example);

    TbPlatform selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") TbPlatform record, @Param("example") TbPlatformExample example);

    int updateByExample(@Param("record") TbPlatform record, @Param("example") TbPlatformExample example);

    int updateByPrimaryKeySelective(TbPlatform record);

    int updateByPrimaryKey(TbPlatform record);
}