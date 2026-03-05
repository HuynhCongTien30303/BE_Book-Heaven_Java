package doancuoiki.db_cnpm.QuanLyNhaSach.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class PermissionInterceptorConfiguration implements WebMvcConfigurer {
    @Bean
    PermissionInterceptor getPermissionInterceptor() {
        return new PermissionInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String[] whiteList = {
                "/", "/api/v1/auth/**", "/storage/**",
                "/api/v1/books/**",  "/api/v1/files", "/api/v1/categories","/api/v1/books",
                "/api/v1/payment/**",  "/swagger-ui/**",
                "/swagger-ui.html", "/v3/api-docs/**", "/api/v1/excel/export", "/api/v1/auth/logout","/api/v1/chat/**", "/api/v1/AI/**",
                "/api/v1/pay-os/**", "/api/v1/auth/change-password-retry", "/api/v1/auth/retry-password",
                "/api/v1//role/modules-active/{name}"
        };
        registry.addInterceptor(getPermissionInterceptor())
                .excludePathPatterns(whiteList);
    }
}
