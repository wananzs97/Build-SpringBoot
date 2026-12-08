package com.yao.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import com.yao.common.pojo.entity.SysUser;
import com.yao.management.pojo.vo.AdminPageVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    Page<AdminPageVO> getAdminPage(Long id);
}
