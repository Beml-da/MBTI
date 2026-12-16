package com.personalityplanet.assessment;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import com.personalityplanet.common.OnboardingException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
class Questionnaire {
    private static final List<String> AXES = List.of("EI", "SN", "TF", "JP");
    private record Item(int questionNo, String axis, String scenario, String optionA, String optionB,
                        String aPole, String bPole) {}
    private record Bank(String version, String ruleVersion, List<Integer> presentationOrder, List<Item> questions) {}
    record Prompt(int questionNo, String scenario, String optionA, String optionB) {}
    record Dimension(String axis, int score, int secondPercent, String suggestion) {}

    private final Bank bank;
    private final List<Prompt> prompts;

    Questionnaire(ObjectMapper json) throws IOException {
        try (var stream = new ClassPathResource("pilot-1.0.json").getInputStream()) {
            bank = json.readValue(stream, Bank.class);
        }
        var items = bank.questions.stream().collect(Collectors.toMap(Item::questionNo, item -> item));
        if (items.size() != 32 || bank.presentationOrder.size() != 32
                || !new HashSet<>(bank.presentationOrder).equals(items.keySet())
                || AXES.stream().anyMatch(axis -> bank.questions.stream().filter(q -> axis.equals(q.axis)).count() != 8)
                || bank.questions.stream().anyMatch(q -> q.questionNo < 1 || q.questionNo > 32 ||
                    !(q.axis.equals(q.aPole + q.bPole) || q.axis.equals(q.bPole + q.aPole)))) {
            throw new IllegalStateException("题库的维度、方向或展示顺序不完整");
        }
        prompts = bank.presentationOrder.stream().map(items::get)
                .map(q -> new Prompt(q.questionNo, q.scenario, q.optionA, q.optionB)).toList();
    }

    void initialize(AssessmentRecord record) {
        record.questionVersion = bank.version;
        record.ruleVersion = bank.ruleVersion;
    }

    List<Prompt> prompts(AssessmentRecord record) {
        if (!bank.version.equals(record.questionVersion) || !bank.ruleVersion.equals(record.ruleVersion)) {
            throw new OnboardingException(HttpStatus.CONFLICT, "无法加载该版本问卷，请稍后重试。");
        }
        return prompts;
    }

    void score(AssessmentRecord record, Map<Integer, Integer> answers) {
        if (answers.size() != prompts(record).size() || prompts.stream().anyMatch(q -> !answers.containsKey(q.questionNo))) {
            throw new OnboardingException(HttpStatus.BAD_REQUEST, "还有题目未完成。");
        }
        Map<String, Integer> sums = new HashMap<>();
        for (var question : bank.questions) {
            int value = answers.get(question.questionNo) - 3;
            sums.merge(question.axis, question.axis.startsWith(question.aPole) ? value : -value, Integer::sum);
        }
        record.scoreEi = sums.get("EI");
        record.scoreSn = sums.get("SN");
        record.scoreTf = sums.get("TF");
        record.scoreJp = sums.get("JP");
        record.suggestedType = dimensions(record).stream().map(Dimension::suggestion).collect(Collectors.joining());
    }

    List<Dimension> dimensions(AssessmentRecord record) {
        if (record.scoreEi == null) return List.of();
        return List.of(dimension("EI", record.scoreEi), dimension("SN", record.scoreSn),
                dimension("TF", record.scoreTf), dimension("JP", record.scoreJp));
    }

    private Dimension dimension(String axis, int score) {
        int percent = ((score + 16) * 100 + 16) / 32;
        String suggestion = Math.abs(score) <= 2 ? "?" : String.valueOf(axis.charAt(score > 0 ? 1 : 0));
        return new Dimension(axis, score, percent, suggestion);
    }
}
