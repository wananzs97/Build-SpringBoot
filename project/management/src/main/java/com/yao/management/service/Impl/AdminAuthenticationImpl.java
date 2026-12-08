package com.yao.management.service.Impl;

import com.yao.common.config.JwtProperties;
import com.yao.common.exception.BusinessException;
import com.yao.common.filter.JwtAuthenticationImpl;
import com.yao.common.filter.JwtAuthenticationService;
import com.yao.common.pojo.entity.SysUser;
import com.yao.common.result.ResultCode;
import com.yao.common.utils.JWTUtil;
import com.yao.management.mapper.SysMenuMapper;
import com.yao.management.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class AdminAuthenticationImpl implements JwtAuthenticationService {

    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    private final Integer ADMIN_USER_STATUS = 1;

    @Override
    public Authentication getAuthentication(String token) {
        Claims claims = JWTUtil.parseToken(token,jwtProperties.getSecret());
        if (claims == null){
            return null;
        }
        Long adminId = Long.valueOf(claims.get("id").toString());
        SysUser sysUser = sysUserMapper.selectById(adminId);
        if (sysUser == null){
            throw new BusinessException(ResultCode.ERROR,"用户不存在");
        }
        if (sysUser.getStatus().equals(ADMIN_USER_STATUS)){
            throw new BusinessException(ResultCode.ERROR,"用户状态异常");
        }
        List<String> permissions= sysMenuMapper.selectPermissionByAdminId(adminId);
        List<SimpleGrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        return new JwtAuthenticationImpl(sysUser,authorities);
    }
}
