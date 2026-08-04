package com.huiyi.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.huiyi.common.result.R;
import com.huiyi.utils.CaptchaCache;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Tag(name = "图形验证码")
@RestController
@RequestMapping("/captcha")
public class CaptchaController {

    @Autowired
    private CaptchaCache captchaCache;

    @Operation(summary = "获取图形验证码")
    @GetMapping
    public R<?> get() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 30);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String code = captcha.getCode();
        captchaCache.put(uuid, code);

        // 手动将 BufferedImage 转为 Base64，避免 JDK 版本兼容问题
        String base64 = "";
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            ImageIO.write(captcha.getImage(), "png", bos);
            base64 = Base64.getEncoder().encodeToString(bos.toByteArray());
        } catch (IOException e) {
            // fallback: 尝试 Hutool 内置方法
            base64 = captcha.getImageBase64Data();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("uuid", uuid);
        data.put("img", "data:image/png;base64," + base64);
        return R.ok(data);
    }
}
