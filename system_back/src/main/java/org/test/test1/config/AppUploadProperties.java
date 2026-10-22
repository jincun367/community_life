package org.test.test1.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppUploadProperties {

    /**
     * 上传根目录（默认在用户主目录，不落在项目仓库内）
     */
    private String uploadDir = System.getProperty("user.home") + "/deal_system_uploads";

    /** 改路径前落在项目目录下的旧上传目录，用于兼容历史图片 */
    private String legacyUploadDir = System.getProperty("user.dir") + "/uploads";

    public Path uploadRoot() {
        return Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path legacyUploadRoot() {
        return Path.of(legacyUploadDir).toAbsolutePath().normalize();
    }

    public Path productsDir() {
        return uploadRoot().resolve("products");
    }

    public Path legacyProductsDir() {
        return legacyUploadRoot().resolve("products");
    }
}
