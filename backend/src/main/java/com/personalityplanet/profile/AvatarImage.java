package com.personalityplanet.profile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

import com.personalityplanet.common.OnboardingException;
import org.springframework.http.HttpStatus;

final class AvatarImage {
    private static final Set<String> PRESETS = Set.of("lilac", "sea", "blue", "dawn");
    private static final String PREFIX = "data:image/jpeg;base64,";

    private AvatarImage() {}

    // 浏览器先裁成方形缩略图。服务端只保留重编码后的像素，不存原文件、文件名或拍摄信息。
    static String normalize(String value) {
        if (PRESETS.contains(value)) return value;
        if (!value.startsWith(PREFIX) || value.length() > 350000) throw invalid();
        var reader = ImageIO.getImageReadersByFormatName("JPEG").next();
        try {
            byte[] bytes = Base64.getDecoder().decode(value.substring(PREFIX.length()));
            try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
                reader.setInput(stream, true, true);
                int size = reader.getWidth(0);
                if (size > 512 || size < 1 || reader.getHeight(0) != size) throw invalid();
                var output = new ByteArrayOutputStream();
                if (!ImageIO.write(reader.read(0), "jpeg", output)) throw invalid();
                return PREFIX + Base64.getEncoder().encodeToString(output.toByteArray());
            }
        } catch (IOException | IllegalArgumentException e) {
            throw invalid();
        } finally {
            reader.dispose();
        }
    }

    private static OnboardingException invalid() {
        return new OnboardingException(HttpStatus.BAD_REQUEST, "无法读取头像，请重新选择图片。");
    }
}
