package com.typroject.tyblogserver.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "tyblog.upload")
public class UploadConfig {
    private String path;
    private String urlPrefix;
}