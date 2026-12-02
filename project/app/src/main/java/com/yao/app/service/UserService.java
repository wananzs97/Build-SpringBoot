package com.yao.app.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yao.common.pojo.entity.User;


public interface UserService extends IService<User> {
    User createUser(User userDTO);

    Object userLogin(User userDTO);

}
