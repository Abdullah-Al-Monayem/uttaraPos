package com.uttarabank.bqrmerchantacquisition.config;

import com.uttarabank.bqrmerchantacquisition.authentication.security.ForcePasswordChangeInterceptor;
import com.uttarabank.bqrmerchantacquisition.system.interceptor.MaintenanceModeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final ForcePasswordChangeInterceptor forcePasswordChangeInterceptor;
    private final MaintenanceModeInterceptor maintenanceModeInterceptor;

    public WebMvcConfig(ForcePasswordChangeInterceptor forcePasswordChangeInterceptor,
                        MaintenanceModeInterceptor maintenanceModeInterceptor) {
        this.forcePasswordChangeInterceptor = forcePasswordChangeInterceptor;
        this.maintenanceModeInterceptor = maintenanceModeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Maintenance Mode Interceptor runs first
        registry.addInterceptor(maintenanceModeInterceptor)
                .addPathPatterns("/**");

        // Force Password Change Interceptor runs after maintenance checks
        registry.addInterceptor(forcePasswordChangeInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/force-change-password",
                        "/maintenance",
                        "/logout",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/vendor/**",
                        "/favicon.ico",
                        "/error/**"
                );
    }
}
