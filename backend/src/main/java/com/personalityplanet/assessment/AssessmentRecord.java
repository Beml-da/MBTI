package com.personalityplanet.assessment;

import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("assessment_record")
public class AssessmentRecord {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long userId;
    public String questionVersion;
    public String ruleVersion;
    public String status;
    public Integer scoreEi, scoreSn, scoreTf, scoreJp;
    public String suggestedType;
    public String finalType;
    public LocalDateTime submittedAt;
    public LocalDateTime decidedAt;
}
