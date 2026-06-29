package com.nancy.service;

import com.nancy.pojo.Menu;
import com.nancy.pojo.TRole;
import java.util.List;
import java.util.Map;

public interface IRoleService {
    List<TRole> list();
    TRole get(Integer id);
    void save(TRole role);
    void update(TRole role);
    void delete(Integer id);
    List<Menu> listMenus();
    Map<String, Object> getRoleMenus(Integer roleId);
    void saveRoleMenu(Integer roleId, List<Integer> menuIds);
}
