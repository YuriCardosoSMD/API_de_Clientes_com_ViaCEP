package one.digitalinnovation.gof.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "one.digitalinnovation.gof.service")
public class FeignConfig {
}
