package com.yao.management.service.Impl;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.yao.common.config.JwtProperties;
import com.yao.common.exception.BusinessException;
import com.yao.common.pojo.entity.SysUser;
import com.yao.common.result.ResultCode;
import com.yao.common.utils.JWTUtil;
import com.yao.management.mapper.SysMenuMapper;
import com.yao.management.mapper.SysRoleMapper;
import com.yao.management.mapper.SysUserMapper;
import com.yao.management.pojo.dto.AdminLoginRequestDTO;
import com.yao.management.pojo.dto.AdminPageRequest;
import com.yao.management.pojo.vo.AdminLoginVO;
import com.yao.management.pojo.vo.AdminPageVO;
import com.yao.management.pojo.vo.MenuVO;
import com.yao.management.pojo.vo.RoleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yao.management.service.AdminService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements AdminService {
    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Override
    public AdminLoginVO login(AdminLoginRequestDTO dto) {
        if (dto == null || dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getUsername().trim().length() > 30
                || dto.getPassword() == null || dto.getPassword().isEmpty()
                || dto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(ResultCode.PASSWORD_FAIL, "请填写有效的账号和密码");
        }
        SysUser sysUser = sysUserMapper.selectOne(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUserName, dto.getUsername().trim()));
        // 仅接受 BCrypt 哈希，不提供明文密码兼容或默认账号回退。
        if (sysUser == null || sysUser.getPassword() == null
                || !PASSWORD_ENCODER.matches(dto.getPassword(), sysUser.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_FAIL, "账号或密码错误");
        }
        if (!Integer.valueOf(0).equals(sysUser.getStatus())
                || !Integer.valueOf(0).equals(sysUser.getDelFlag())) {
            throw new BusinessException(ResultCode.ERROR, "账号已停用或删除，请联系管理员");
        }
        if (jwtProperties.getExpiresDay() <= 0
                || jwtProperties.getSecret() == null || jwtProperties.getSecret().isBlank()) {
            throw new IllegalStateException("后台 JWT 签发配置不完整");
        }
        Duration validity = Duration.ofDays(jwtProperties.getExpiresDay());
        Date expiresAt = Date.from(Instant.now().plus(validity));
        AdminLoginVO adminLoginVO = new AdminLoginVO();
        adminLoginVO.setToken(JWTUtil.createToken(jwtProperties.getSecret(), expiresAt,
                Map.of("id", sysUser.getId())));
        adminLoginVO.setUsername(sysUser.getUserName());
        adminLoginVO.setNickName(sysUser.getNickName());
        adminLoginVO.setExpiresIn(validity.getSeconds());
        return adminLoginVO;
    }

    @Override
    public List<MenuVO> getMenu(Long adminId) {
        List<MenuVO> menu =sysMenuMapper.getMenu(adminId);
        HashMap<Long, MenuVO> menuMap = new HashMap<>();
        ArrayList<MenuVO> menuVOS = new ArrayList<>();
        // 1. 第一次遍历：把所有节点放进 Map，并且初始化它们的 children 列表
        for (MenuVO menuVO : menu) {
            menuVO.setChildren(new ArrayList<>());
            menuMap.put(menuVO.getId(),menuVO);
        }
        // 2. 第二次遍历：建立父子关系
        for (MenuVO menuVO : menu) {
            // 如果 parentId 是 0（或者 null），说明是顶级目录
            if (menuVO.getParentId() ==null || Long.valueOf(0).equals(menuVO.getParentId())) {
                menuVOS.add(menuVO);
            }else {
                // 如果不是顶级，从 Map 中找出它的父节点
                MenuVO parentMenu = menuMap.get(menuVO.getParentId());
                if (parentMenu!=null){
                    parentMenu.getChildren().add(menuVO);
                }
            }
        }
        return menuVOS;
    }

    @Override
    public PageInfo<AdminPageVO> getAdminPage(Long id, AdminPageRequest request) {
        PageHelper.startPage(request.getPage(), request.getPageSize());
        Page<AdminPageVO> adminPageVOIPage=sysUserMapper.getAdminPage(id);
        List<AdminPageVO> records = adminPageVOIPage.getResult();
        if (records.isEmpty()) {
            return new PageInfo<>(adminPageVOIPage);
        }
        ArrayList<Long> adminIds = new ArrayList<>();
        for (AdminPageVO record : records) {
            adminIds.add(record.getId());
        }
        List<RoleVO> roleVOS=sysRoleMapper.selectRoleByAdminIds(adminIds);
        Map<Long, List<RoleVO>> rolos = roleVOS.stream().collect(Collectors.groupingBy(RoleVO::getUserId));
        for (AdminPageVO record : records) {
            List<RoleVO> rolesVo = rolos.get(record.getId());
            if (rolesVo == null){
                rolesVo = new ArrayList<>();
            }
            record.setRoles(rolesVo);
        }
        return new PageInfo<>(adminPageVOIPage);
    }
}
