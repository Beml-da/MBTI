package com.personalityplanet.assessment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.personalityplanet.common.OnboardingException;
import com.personalityplanet.profile.ProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AssessmentService {
    record Detail(long id, String status, String version, String ruleVersion, List<Questionnaire.Prompt> questions,
                  Map<Integer, Integer> answers, List<Questionnaire.Dimension> dimensions,
                  String suggestedType, String finalType, ProfileService.Summary profile) {}

    private final ProfileService profiles;
    private final AssessmentRecordMapper records;
    private final AssessmentAnswerMapper answers;
    private final Questionnaire quiz;

    AssessmentService(ProfileService profiles, AssessmentRecordMapper records,
                      AssessmentAnswerMapper answers, Questionnaire quiz) {
        this.profiles = profiles;
        this.records = records;
        this.answers = answers;
        this.quiz = quiz;
    }

    private AssessmentRecord owned(long userId, long id) {
        var record = records.selectById(id);
        if (record == null || record.userId != userId) {
            throw new OnboardingException(HttpStatus.NOT_FOUND, "找不到这份问卷。");
        }
        return record;
    }

    private Map<Integer, Integer> choices(long recordId) {
        return answers.selectList(Wrappers.<AssessmentAnswer>query().eq("record_id", recordId))
                .stream().collect(Collectors.toMap(a -> a.questionNo, a -> a.optionNo));
    }

    @Transactional(readOnly = true)
    public Detail read(long userId, long id) {
        var record = owned(userId, id);
        return new Detail(id, record.status, record.questionVersion, record.ruleVersion,
                "DRAFT".equals(record.status) ? quiz.prompts(record) : List.of(),
                choices(id), quiz.dimensions(record), record.suggestedType, record.finalType, profiles.read(userId));
    }

    public Detail start(long userId) {
        var profile = profiles.lock(userId);
        var record = profiles.openRecord(userId);
        if (record == null) {
            record = new AssessmentRecord();
            record.userId = userId;
            record.status = "DRAFT";
            quiz.initialize(record);
            records.insert(record);
            profile.skipped = false;
            profiles.save(profile);
        } else if (profile.skipped) {
            profile.skipped = false;
            profiles.save(profile);
        }
        return read(userId, record.id);
    }

    public int answer(long userId, long id, int questionNo, int optionNo) {
        profiles.lock(userId);
        var record = owned(userId, id);
        if (!"DRAFT".equals(record.status)) throw OnboardingException.conflict();
        if (optionNo < 1 || optionNo > 5 || quiz.prompts(record).stream().noneMatch(q -> q.questionNo() == questionNo)) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "题目或选项无效。");
        }
        var row = answers.selectOne(Wrappers.<AssessmentAnswer>query()
                .eq("record_id", id).eq("question_no", questionNo));
        if (row == null) {
            row = new AssessmentAnswer();
            row.recordId = id;
            row.questionNo = questionNo;
            row.optionNo = optionNo;
            answers.insert(row);
        } else if (row.optionNo != optionNo) {
            row.optionNo = optionNo;
            answers.updateById(row);
        }
        return optionNo;
    }

    public Detail submit(long userId, long id) {
        var profile = profiles.lock(userId);
        var record = owned(userId, id);
        if ("DRAFT".equals(record.status)) {
            quiz.score(record, choices(id));
            record.status = "PENDING";
            record.submittedAt = LocalDateTime.now();
            records.updateById(record);
            profiles.save(profile);
        }
        return read(userId, id);
    }

    public ProfileService.Summary decide(long userId, long id, long revision, boolean adopt, String type) {
        var profile = profiles.lock(userId);
        var record = owned(userId, id);
        if (!"PENDING".equals(record.status) || revision != profile.revision) throw OnboardingException.conflict();
        if (adopt) {
            // 补全待确认项仍属于问卷确认，改变已有倾向才标记为调整。
            String source = type != null && type.matches(record.suggestedType.replace('?', '.')) ? "QUIZ" : "ADJUSTED";
            profiles.adopt(profile, type, source, id);
            record.finalType = type;
            record.status = "ACCEPTED";
        } else {
            record.status = "DECLINED";
            profile.skipped = profile.mbtiType == null;
            profiles.save(profile);
        }
        record.decidedAt = LocalDateTime.now();
        records.updateById(record);
        return profiles.read(userId);
    }
}
