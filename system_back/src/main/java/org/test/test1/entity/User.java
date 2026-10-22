package org.test.test1.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@Schema(description = "用户实体")
public class User {
    @Schema(description = "用户编号", example = "1")
    private Integer id;

    @Schema(description = "用户名", example = "张三")
    private String username;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "密码", example = "123456")
    private String password;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "个人简介", example = "计算机系大二学生")
    private String bio;

    @Schema(description = "注册时间")
    private LocalDateTime createTime;

    @Schema(description = "角色：user-普通用户, admin-管理员", example = "user")
    private String role;

    public User() {}

    public User(Integer id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }
}