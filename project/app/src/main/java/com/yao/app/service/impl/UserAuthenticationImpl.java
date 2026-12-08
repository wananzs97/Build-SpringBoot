package com.yao.app.service.impl;

import com.yao.app.mapper.UserMapper;
import com.yao.common.config.JwtProperties;
import com.yao.common.exception.BusinessException;
import com.yao.common.filter.JwtAuthenticationImpl;
import com.yao.common.filter.JwtAuthenticationService;
import com.yao.common.pojo.entity.User;
import com.yao.common.result.ResultCode;
import com.yao.common.utils.JWTUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class UserAuthenticationImpl implements JwtAuthenticationService {

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private UserMapper userMapper;

    private final Integer USER_STATUS_NORMAL = 1;

    @Override
    public Authentication getAuthentication(String token) {
        Claims claims = JWTUtil.parseToken(token,jwtProperties.getSecret());
        if (claims == null ){
            return null;
        }
        Long userId= Long.valueOf(claims.get("id").toString());
        User user = userMapper.selectById(userId);
        if (user == null ){
            throw new BusinessException(ResultCode.ERROR,"用户不存在");
        }

        if (!user.getStatus().equals(USER_STATUS_NORMAL)){
            throw new BusinessException(ResultCode.ERROR,"用户被封禁");
        }
        return new JwtAuthenticationImpl(user, List.of());
    }
}
