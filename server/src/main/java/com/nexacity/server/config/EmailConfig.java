package com.nexacity.server.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

@Configuration
public class EmailConfig {

    @Value("${spring.mail.host}")     private String host;
    @Value("${spring.mail.port}")     private int    port;
    @Value("${spring.mail.username}") private String username;
    @Value("${spring.mail.password}") private String password;

    @Bean
    public JavaMailSender mailSender() {
        JavaMailSenderImpl s = new JavaMailSenderImpl();
        s.setHost(host); s.setPort(port);
        s.setUsername(username); s.setPassword(password);
        Properties p = s.getJavaMailProperties();
        p.put("mail.transport.protocol", "smtp");
        p.put("mail.smtp.auth",           "true");
        p.put("mail.smtp.starttls.enable","true");
        p.put("mail.smtp.ssl.trust",       host);
        return s;
    }

    @Bean
    public SpringResourceTemplateResolver emailTemplateResolver() {
        SpringResourceTemplateResolver r = new SpringResourceTemplateResolver();
        r.setPrefix("classpath:/templates/email/");
        r.setSuffix(".html");
        r.setTemplateMode(TemplateMode.HTML);
        r.setCharacterEncoding(StandardCharsets.UTF_8.name());
        r.setOrder(1);
        r.setCheckExistence(true);
        return r;
    }

    @Bean
    public SpringTemplateEngine templateEngine(SpringResourceTemplateResolver emailTemplateResolver) {
        SpringTemplateEngine e = new SpringTemplateEngine();
        e.addTemplateResolver(emailTemplateResolver);
        e.setEnableSpringELCompiler(true);
        return e;
    }
}
