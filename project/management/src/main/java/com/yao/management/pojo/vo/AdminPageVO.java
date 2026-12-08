package com.yao.management.pojo.vo;

import com.yao.management.pojo.entity.SysRole;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AdminPageVO {

    private Long id;
    private String userName;
    private String nickName;
    private String phoneNumber;
    private Integer status;
    private LocalDateTime createTime;
    private List<RoleVO> roles;
}
