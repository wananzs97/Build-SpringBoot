package com.yao.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.yao.common.pojo.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
