package com.personalityplanet.profile;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.personalityplanet.assessment.AssessmentRecord;
import com.personalityplanet.assessment.AssessmentRecordMapper;
import com.personalityplanet.common.OnboardingException;
import com.personalityplanet.mapper.AppUserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {
    public record Summary(String state, String type, String source, LocalDateTime confirmedAt,
                          long revision, Long progressId, String progressStatus) {}

    private final AppUserMapper accounts;
    private final UserProfileMapper profiles;
    private final AssessmentRecordMapper records;

    ProfileService(AppUserMapper accounts, UserProfileMapper profiles, AssessmentRecordMapper records) {
        this.accounts = accounts;
        this.profiles = profiles;
        this.records = records;
    }

    public AssessmentRecord openRecord(long userId) {
        return records.selectOne(Wrappers.<AssessmentRecord>query().eq("user_id", userId)
                .in("status", "DRAFT", "PENDING"));
    }

    @Transactional(readOnly = true)
    public Summary read(long userId) {
        var profile = profiles.selectById(userId);
        if (profile == null) return new Summary("NEW", null, null, null, 0, null, null);
        var open = openRecord(userId);
        String state = profile.mbtiType != null ? "ACTIVE" : profile.skipped ? "SKIPPED"
                : open != null ? open.status : "NEW";
        return new Summary(state, profile.mbtiType, profile.typeSource, profile.confirmedAt,
                profile.revision, open == null ? null : open.id, open == null ? null : open.status);
    }

    // 同一账号的写操作在一个事务内串行执行，包括首次还没有档案的情况。
    @Transactional(propagation = Propagation.MANDATORY)
    public UserProfile lock(long userId) {
        accounts.lockAccount(userId);
        var profile = profiles.selectById(userId);
        if (profile == null) {
            profile = new UserProfile();
            profile.userId = userId;
            profiles.insert(profile);
        }
        return profile;
    }

    public void save(UserProfile profile) {
        profile.revision++;
        profiles.updateById(profile);
    }

    public void adopt(UserProfile profile, String type, String source, Long recordId) {
        if (type == null || !type.matches("[EI][SN][TF][JP]")) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "请确认完整的四字母类型。");
        }
        profile.mbtiType = type;
        profile.typeSource = source;
        profile.activeRecordId = recordId;
        profile.confirmedAt = LocalDateTime.now();
        profile.skipped = false;
        save(profile);
    }

    @Transactional
    public Summary skip(long userId, long revision) {
        var profile = lock(userId);
        if (profile.revision != revision) throw OnboardingException.conflict();
        if (profile.mbtiType == null && !profile.skipped) {
            profile.skipped = true;
            save(profile);
        }
        return read(userId);
    }

    @Transactional
    public Summary clear(long userId, long revision) {
        var profile = lock(userId);
        if (profile.revision != revision) throw OnboardingException.conflict();
        profile.mbtiType = null;
        profile.typeSource = null;
        profile.confirmedAt = null;
        profile.activeRecordId = null;
        profile.skipped = true;
        save(profile);
        return read(userId);
    }

    @Transactional
    public Summary manual(long userId, long revision, String type) {
        var profile = lock(userId);
        if (profile.revision != revision) throw OnboardingException.conflict();
        adopt(profile, type, "MANUAL", null);
        return read(userId);
    }
}
