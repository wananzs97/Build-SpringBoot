package com.yao.management.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限表
 */
@Data
@TableName("sys_menu")
public class SysMenu implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 菜单ID */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 菜单名称 */
    private String menuName;

    /** 父菜单ID，0表示根 */
    private Integer parentId;

    /** 显示顺序 */
    private Integer orderNum;

    /** 路由地址 */
    private String path;

    /** 组件地址 */
    private String component;

    /** 菜单类型：M目录 C菜单 F按钮 */
    private String menuType;

    /** 是否显示：0显示 1隐藏 */
    private String visible;

    /** 状态：0正常 1停用 */
    private String status;

    /** 权限标识 */
    private String perms;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;

    // ===== 以下为非表字段，用于组装菜单树 =====

    /** 子菜单（构建树形结构时填充，不映射数据库列） */
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();
}