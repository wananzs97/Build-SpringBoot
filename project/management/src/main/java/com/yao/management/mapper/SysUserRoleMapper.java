package com.yao.management.mapper;


import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysUserRoleMapper{
    void inserByBatch(Long id, List<Integer> roles);
}
