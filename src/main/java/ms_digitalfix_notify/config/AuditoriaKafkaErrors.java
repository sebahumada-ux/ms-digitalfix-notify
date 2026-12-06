package ms_digitalfix_notify.config;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@ConditionalOnProperty(name="app.kafka.audit.enabled", havingValue="true")
public class AuditoriaKafkaErrors {
    @Bean
    CommonErrorHandler auditoriaErrorHandler() {
        var log = LoggerFactory.getLogger(AuditoriaKafkaErrors.class);
        return new DefaultErrorHandler((record, ex) -> log.error(
                "AUDITORIA descartó evento inválido: topic={}, partition={}, offset={}",
                record.topic(), record.partition(), record.offset(), ex), new FixedBackOff(1000L, 2L));
    }
}
