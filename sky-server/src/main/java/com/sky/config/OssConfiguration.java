package com.sky.config;

import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class OssConfiguration {
    
    @Value("${sky.alioss.endpoint}")
    private String endpoint;
    
    @Value("${sky.alioss.access-key-id}")
    private String accessKeyId;
    
    @Value("${sky.alioss.access-key-secret}")
    private String accessKeySecret;
    
    @Value("${sky.alioss.bucket-name}")
    private String bucketName;
    
    @Bean
    @ConditionalOnMissingBean
    public AliOssUtil aliOssUtil() {
        log.info("开始创建阿里云文件上传客户端");
        return new AliOssUtil(endpoint, accessKeyId, accessKeySecret, bucketName);
    }
}
