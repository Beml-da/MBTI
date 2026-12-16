package com.personalityplanet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalityplanet.entity.AppUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {
}
