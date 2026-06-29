package com.nancy.controller;

import com.nancy.pojo.TRole;
import com.nancy.service.IRoleService;
import com.nancy.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private IRoleService roleService;

    @GetMapping
    public Result list() { return Result.success(roleService.list()); }

    @GetMapping("/{id}")
    public Result get(@PathVariable Integer id) { return Result.success(roleService.get(id)); }

    @PostMapping
    public Result save(@RequestBody TRole role) { roleService.save(role); return Result.success(); }

    @PutMapping
    public Result update(@RequestBody TRole role) { roleService.update(role); return Result.success(); }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) { roleService.delete(id); return Result.success(); }

    @GetMapping("/menus")
    public Result listMenus() { return Result.success(roleService.listMenus()); }

    @GetMapping("/{roleId}/menus")
    public Result getRoleMenus(@PathVariable Integer roleId) {
        return Result.success(roleService.getRoleMenus(roleId));
    }

    @PostMapping("/{roleId}/menus")
    public Result saveRoleMenu(@PathVariable Integer roleId, @RequestBody List<Integer> menuIds) {
        roleService.saveRoleMenu(roleId, menuIds);
        return Result.success();
    }
}
