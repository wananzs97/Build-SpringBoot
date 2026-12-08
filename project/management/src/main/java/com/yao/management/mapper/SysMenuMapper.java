package com.yao.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yao.management.pojo.entity.SysMenu;
import com.yao.management.pojo.vo.MenuVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Set;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
    List<String> selectPermissionByAdminId(Long adminId);

    List<MenuVO> getMenu(Long adminId);
}
