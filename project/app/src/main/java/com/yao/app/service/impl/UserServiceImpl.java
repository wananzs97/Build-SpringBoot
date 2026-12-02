package com.yao.app.service.impl;


import cn.hutool.Hutool;
import cn.hutool.crypto.BCUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yao.app.mapper.UserMapper;
import com.yao.app.service.UserService;
import com.yao.common.config.JwtProperties;
import com.yao.common.exception.BusinessException;
import com.yao.common.result.ResultCode;
import com.yao.common.utils.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.yao.common.pojo.entity.User;

import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public User createUser(User userDTO) {
        User isUser = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getPhone, userDTO.getPhone()));
        if (isUser !=null){
            throw new BusinessException(ResultCode.USER_EXISTS,"用户已存在");
        }
        User user = new User();
        user.setPhone(userDTO.getPhone());
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        String passwordHash = userDTO.getPasswordHash();
        String hashpw = BCrypt.hashpw(passwordHash);
        user.setPasswordHash(hashpw);
        user.setStatus(1);
        userMapper.insert(user);
        return user;
    }

    @Override
    public Object userLogin(User userDTO) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getPhone, userDTO.getPhone()));
        if (user == null){
           throw  new BusinessException(ResultCode.ERROR,"用户不存在");
        }
        String passwordHash = userDTO.getPasswordHash();
        if (!passwordHash.equals(user.getPasswordHash())){
            throw new BusinessException(ResultCode.PASSWORD_FAIL,"密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("name",user.getUsername());

        //转换毫米数
        long validityMillis = TimeUnit.DAYS.toMillis(jwtProperties.getExpiresDay());
        //计算过期时间
        Date expiresAt = new Date(System.currentTimeMillis() + validityMillis);

        return JWTUtil.createToken(jwtProperties.getSecret(),expiresAt ,claims);
    }
}
