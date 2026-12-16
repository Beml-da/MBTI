package com.personalityplanet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.personalityplanet.entity.AppUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {
    @Select("SELECT id FROM app_user WHERE id = #{id} FOR UPDATE")
    long lockAccount(long id);
}
