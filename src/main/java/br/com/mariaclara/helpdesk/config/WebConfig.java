package br.com.mariaclara.helpdesk.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Faz o endereço /suporte abrir a página do suporte (suporte.html). */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/suporte").setViewName("forward:/suporte.html");
        registry.addViewController("/suporte/").setViewName("forward:/suporte.html");
    }
}
