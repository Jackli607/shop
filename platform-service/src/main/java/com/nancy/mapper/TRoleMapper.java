package com.nancy.mapper;

import com.nancy.pojo.TRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TRoleMapper {
    TRole selectByPrimaryKey(Integer roleId);
    List<TRole> selectAll();
    void insert(TRole role);
    void updateByPrimaryKey(TRole role);
    void deleteByPrimaryKey(Integer roleId);
    void insertRoleMenu(@Param("roleId") Integer roleId, @Param("menuIds") List<Integer> menuIds);
    void deleteRoleMenuByRoleId(Integer roleId);
    List<Integer> selectMenuIdsByRoleId(Integer roleId);
}
