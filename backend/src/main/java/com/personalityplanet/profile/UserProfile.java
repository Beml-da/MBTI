package com.personalityplanet.profile;

import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("user_profile")
public class UserProfile {
    @TableId(type = IdType.INPUT)
    public Long userId;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    public String mbtiType;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    public String typeSource;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    public Long activeRecordId;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    public LocalDateTime confirmedAt;
    public boolean skipped;
    public long revision;
}
