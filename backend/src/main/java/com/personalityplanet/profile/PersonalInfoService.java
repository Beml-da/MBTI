package com.personalityplanet.profile;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import com.personalityplanet.common.OnboardingException;
import com.personalityplanet.mapper.AppUserMapper;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
public class PersonalInfoService {
    private static final List<String> INTERESTS = List.of(
            "电影", "音乐", "摄影", "阅读", "旅行", "美食", "散步", "游戏",
            "动漫", "运动", "绘画", "写作", "宠物", "手作", "观星", "科技");
    private static final List<String> GOALS = List.of(
            "结识朋友", "分享日常", "找人倾诉", "寻找搭子", "交流兴趣", "共同成长");

    public record Form(
            @NotNull @PositiveOrZero Long revision,
            @NotBlank(message = "请填写昵称") @Size(max = 20, message = "昵称最多 20 个字符") String nickname,
            @NotBlank @Size(max = 350000, message = "头像太大，请重新上传") String avatar,
            @NotNull @Pattern(regexp = "未填写|男|女|其他", message = "请选择有效的性别选项") String gender,
            @PastOrPresent(message = "生日不能晚于今天") LocalDate birthday,
            @NotNull @Size(max = 120, message = "个人简介最多 120 个字符") String bio,
            @NotNull @Size(max = 6, message = "兴趣最多选择 6 个") List<@NotBlank String> interests,
            @NotNull @Size(max = 3, message = "交流目的最多选择 3 个") List<@NotBlank String> goals) {}

    public record Details(Form info, List<String> interestOptions, List<String> goalOptions) {}

    private final AppUserMapper accounts;
    private final PersonalInfoMapper infos;
    private final ObjectMapper json;

    PersonalInfoService(AppUserMapper accounts, PersonalInfoMapper infos, ObjectMapper json) {
        this.accounts = accounts;
        this.infos = infos;
        this.json = json;
    }

    private Details details(PersonalInfo row) {
        Form form = row == null
                ? new Form(0L, "", "lilac", "未填写", null, "", List.of(), List.of())
                : new Form(row.revision, row.nickname, row.avatar, row.gender, row.birthday, row.bio,
                    List.of(json.readValue(row.interestsJson, String[].class)),
                    List.of(json.readValue(row.goalsJson, String[].class)));
        return new Details(form, INTERESTS, GOALS);
    }

    public Details read(long userId) {
        return details(infos.selectById(userId));
    }

    private String tags(List<String> selected, List<String> options) {
        if (selected.size() != new HashSet<>(selected).size() || !options.containsAll(selected)) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "标签无效或重复，请重新选择。");
        }
        return json.writeValueAsString(selected);
    }

    @Transactional
    public Details save(long userId, Form form) {
        if (form.nickname().codePoints().anyMatch(Character::isISOControl)) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "昵称中不能包含换行或控制字符。");
        }
        if (form.birthday() != null && form.birthday().getYear() < 1900) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "请填写 1900 年及以后的生日。");
        }
        // 资料版本独立于人格测评，保存资料不会改变答题进度或已确认的人格。
        accounts.lockAccount(userId);
        var row = infos.selectById(userId);
        boolean creating = row == null;
        if (creating) {
            row = new PersonalInfo();
            row.userId = userId;
        }
        if (row.revision != form.revision()) {
            throw new OnboardingException(HttpStatus.CONFLICT, "资料已在其他页面更新，请读取最新资料后再编辑。");
        }
        row.nickname = form.nickname().strip();
        row.gender = form.gender();
        row.birthday = form.birthday();
        row.bio = form.bio().strip();
        row.interestsJson = tags(form.interests(), INTERESTS);
        row.goalsJson = tags(form.goals(), GOALS);
        if (!form.avatar().equals(row.avatar)) row.avatar = AvatarImage.normalize(form.avatar());
        row.revision++;
        if (creating) infos.insert(row);
        else infos.updateById(row);
        return details(row);
    }
}
