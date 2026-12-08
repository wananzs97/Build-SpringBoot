package com.yao.app.controller;

import com.yao.app.service.UserService;
import com.yao.common.result.Result;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yao.common.pojo.entity.User;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    @PostMapping("/creat")
    public Result<User> creat(@RequestBody User userDTO) {
        return Result.success(userService.createUser(userDTO));
    }

    @PostMapping("/login")
    public Result<?> userlogin(@RequestBody User userDTO){

        return Result.success(userService.userLogin(userDTO));
    }
}
