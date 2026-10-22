package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "建议反馈模块", description = "用户提交建议，发送至开发者邮箱")
@RestController
@RequestMapping("/suggestion")
public class SuggestionController {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String toEmail;

    @PostMapping("/send")
    @Operation(summary = "发送建议", description = "用户提交建议内容，通过邮件发送给开发者")
    public Map<String, Object> send(@RequestParam("content") String content) {
        Map<String, Object> result = new HashMap<>();

        if (content == null || content.trim().isEmpty()) {
            result.put("code", 400);
            result.put("msg", "建议内容不能为空");
            return result;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(toEmail);
            helper.setTo(toEmail);
            helper.setSubject("[社区生活圈] 用户建议反馈");
            helper.setText(content, true);

            mailSender.send(message);

            result.put("code", 200);
            result.put("msg", "感谢你的建议，我们已收到！");
        } catch (MessagingException e) {
            result.put("code", 500);
            result.put("msg", "发送失败，请稍后重试");
        }

        return result;
    }
}