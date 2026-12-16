package com.personalityplanet.assessment;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("assessment_answer")
public class AssessmentAnswer {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long recordId;
    public int questionNo;
    public int optionNo;
}
