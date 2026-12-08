package com.yao.management.pojo.vo;

import lombok.Data;

@Data
public class AdminLoginVO {
    private String token;
    private String username;
    private String nickName;
    /** Token 有效时长，单位秒。 */
    private long expiresIn;
}
