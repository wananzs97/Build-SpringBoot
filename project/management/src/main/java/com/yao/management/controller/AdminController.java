package com.yao.management.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.yao.common.pojo.entity.SysUser;
import com.yao.common.result.Result;
import com.yao.management.pojo.dto.AddAdminRequest;
import com.yao.management.pojo.dto.AdminLoginRequestDTO;
import com.yao.management.pojo.dto.AdminPageRequest;
import com.yao.management.pojo.entity.SysRole;
import com.yao.management.pojo.vo.AdminLoginVO;
import com.yao.management.pojo.vo.AdminPageVO;
import com.yao.management.pojo.vo.MenuVO;
import com.yao.management.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody AdminLoginRequestDTO dto){

        return Result.success(adminService.login(dto));
    }


    @GetMapping("/menu")
    public Result<List<MenuVO>> getMenu(@AuthenticationPrincipal SysUser admin){
        return Result.success(adminService.getMenu(admin.getId()));
    }

    @GetMapping()
    public Result<PageInfo<AdminPageVO>> getAdminPage(
             AdminPageRequest request,
            @AuthenticationPrincipal SysUser admin){
        return Result.success(adminService.getAdminPage(admin.getId(),request));
    }

    @PostMapping("/add")
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<?> addAdmin( @AuthenticationPrincipal SysUser admin, @RequestBody @Valid AddAdminRequest request){
        adminService.addAdmin(request,admin.getUserName());
        return Result.success();
    }

    @GetMapping("/role")
    public Result<List<SysRole>> getRolePage(@AuthenticationPrincipal SysUser admin){
        return Result.success(adminService.getSysRole());
    }

}

