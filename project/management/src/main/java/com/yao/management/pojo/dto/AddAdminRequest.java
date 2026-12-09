package com.yao.management.pojo.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class AddAdminRequest {
    @NotBlank(message = "用户名不能为空")
    private String userName;
    private String nickName;
    @NotNull(message = "手机号不能为空")
    private String phoneNumber;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotEmpty(message = "权限不能为空")
    private List<Integer> roles;
}
