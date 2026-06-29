package com.nancy.service.impl;

import com.nancy.mapper.MenuMapper;
import com.nancy.mapper.TRoleMapper;
import com.nancy.pojo.Menu;
import com.nancy.pojo.TRole;
import com.nancy.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RoleServiceImpl implements IRoleService {

    @Autowired
    private TRoleMapper roleMapper;
    @Autowired
    private MenuMapper menuMapper;

    @Override
    public List<TRole> list() { return roleMapper.selectAll(); }

    @Override
    public TRole get(Integer id) { return roleMapper.selectByPrimaryKey(id); }

    @Override
    public void save(TRole role) { roleMapper.insert(role); }

    @Override
    public void update(TRole role) { roleMapper.updateByPrimaryKey(role); }

    @Override
    public void delete(Integer id) {
        roleMapper.deleteRoleMenuByRoleId(id);
        roleMapper.deleteByPrimaryKey(id);
    }

    @Override
    public List<Menu> listMenus() { return menuMapper.selectAll(); }

    @Override
    public Map<String, Object> getRoleMenus(Integer roleId) {
        List<Integer> checkedIds = roleMapper.selectMenuIdsByRoleId(roleId);
        List<Menu> allMenus = menuMapper.selectAll();
        Map<String, Object> result = new HashMap<>();
        result.put("checkedIds", checkedIds);
        result.put("menus", allMenus);
        return result;
    }

    @Override
    public void saveRoleMenu(Integer roleId, List<Integer> menuIds) {
        roleMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            roleMapper.insertRoleMenu(roleId, menuIds);
        }
    }
}
