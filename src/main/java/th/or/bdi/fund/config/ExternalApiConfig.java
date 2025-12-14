package th.or.bdi.fund.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration สำหรับ external API client
 * RestTemplateBuilder จะเพิ่ม Jackson converter อัตโนมัติเมื่อมี
 * spring-boot-starter-web
 */
@Configuration
public class ExternalApiConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000); // 10 seconds
        factory.setReadTimeout(30000); // 30 seconds

        return builder
                .requestFactory(() -> factory)
                .build();
    }
}
