package com.aries.admin.config;

import lombok.RequiredArgsConstructor;

import com.aries.admin.security.interceptor.ProductionReadOnlyInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Spring MVC 配置类
 *
 * @author Aries.wq
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.path:./upload}")
    private String uploadPath;

    
    private final ProductionReadOnlyInterceptor productionReadOnlyInterceptor;


    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加生产环境只读拦截器
        registry.addInterceptor(productionReadOnlyInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/admin/**",
                        "/static/**",
                        "/public/**",
                        "/webjars/**",
                        "/favicon.ico",
                        "/error",
                        "/druid/**",
                        "/actuator/**",
                        "/sqlLog.html",
                        "/sqlLog/**"
                );

        log.info("拦截器已配置：只读拦截（签名机制已由 RSA/AES-GCM 取代，规范 0.5）");
    }

    /**
     * 配置静态资源访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 管理端前端（Vue 打包产物），子路由不存在时回退 index.html
        log.info("配置管理端静态资源: classpath:/static/admin/ -> /admin/**");
        registry.addResourceHandler("/admin/**")
                .addResourceLocations("classpath:/static/admin/")
                .setCachePeriod(3600)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        return location.createRelative("index.html");
                    }
                });

        // 配置本地文件上传目录映射
        String filePath = "file:" + uploadPath + "/";
        log.info("配置本地上传文件目录映射: {} -> /file/**", filePath);
        registry.addResourceHandler("/file/**")
                .addResourceLocations(filePath)
                .setCachePeriod(3600)
                .resourceChain(true);

        log.info("上传目录物理路径: {}", uploadPath);
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/admin", "/admin/");
        registry.addViewController("/admin/").setViewName("forward:/admin/index.html");
    }
} 
