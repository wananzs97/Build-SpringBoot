package com.yao.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yao.management.pojo.entity.SysRole;
import com.yao.management.pojo.vo.RoleVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    List<RoleVO> selectRoleByAdminIds(List<Long> ids);
}
