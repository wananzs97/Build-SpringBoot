package com.yao.management.service;



import com.baomidou.mybatisplus.spring.service.IService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.yao.common.pojo.entity.SysUser;
import com.yao.management.pojo.dto.AddAdminRequest;
import com.yao.management.pojo.dto.AdminLoginRequestDTO;
import com.yao.management.pojo.dto.AdminPageRequest;
import com.yao.management.pojo.entity.SysRole;
import com.yao.management.pojo.vo.AdminLoginVO;
import com.yao.management.pojo.vo.AdminPageVO;
import com.yao.management.pojo.vo.MenuVO;

import java.util.List;

public interface AdminService extends IService<SysUser> {
    AdminLoginVO login(AdminLoginRequestDTO dto);

    List<MenuVO> getMenu(Long adminId);

    PageInfo<AdminPageVO> getAdminPage(Long id, AdminPageRequest request);

    void addAdmin(AddAdminRequest request,String adminName);

    List<SysRole> getSysRole();
}
