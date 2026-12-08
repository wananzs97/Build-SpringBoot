package com.yao.management.pojo.vo;

import lombok.Data;

import java.util.List;

@Data
public class MenuVO {
    //	菜单 ID
    private Long id;
    //父菜单 ID，用于构建菜单树
    private Long parentId;
    //菜单名称
    private String menuName;
    //类型：M 目录、C 菜单、F 按钮
    private String menuType;
    //前端路由地址
    private String path;
    //前端页面组件标识
    private String component;
    //排序
    private Integer orderNum;
    //是否显示：0 显示、1 隐藏
    private Integer visible;
    //权限标识
    private String perms;

    private List<MenuVO> children;
}
