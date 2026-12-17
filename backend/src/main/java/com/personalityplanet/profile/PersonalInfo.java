package com.personalityplanet.profile;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("user_personal_info")
public class PersonalInfo {
    @TableId(type = IdType.INPUT)
    public Long userId;
    public String nickname;
    public String avatar;
    public String gender;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    public LocalDate birthday;
    public String bio;
    public String interestsJson;
    public String goalsJson;
    public long revision;
}
