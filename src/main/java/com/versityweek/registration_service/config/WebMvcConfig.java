package com.versityweek.registration_service.config;

import com.versityweek.registration_service.security.CurrentParticipantArgumentResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final CurrentParticipantArgumentResolver currentParticipantArgumentResolver;

    public WebMvcConfig(CurrentParticipantArgumentResolver currentParticipantArgumentResolver) {
        this.currentParticipantArgumentResolver = currentParticipantArgumentResolver;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(currentParticipantArgumentResolver);
    }
}
