package ms_digitalfix_notify.listener;

import ms_digitalfix_notify.dto.OrdenKafkaEvento;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="app.kafka.audit.enabled", havingValue="true")
public class AuditoriaKafkaListener {
    private static final Logger log = LoggerFactory.getLogger(AuditoriaKafkaListener.class);
    @KafkaListener(topics="digitalfix.ordenes.eventos", groupId="digitalfix-notify-auditoria",
                   concurrency="${app.kafka.audit.concurrency:1}")
    public void auditar(ConsumerRecord<String,OrdenKafkaEvento> record) {
        var evento = record.value();
        if (evento == null || evento.eventId() == null || evento.workOrderId() == null
                || evento.workOrderId() <= 0 || evento.estado() == null) {
            throw new IllegalArgumentException("Evento de auditoría inválido");
        }
        log.info("AUDITORIA Kafka: evento={}, orden={}, estado={}, partition={}, offset={}",
                evento.eventId(), evento.workOrderId(), evento.estado(), record.partition(), record.offset());
    }
}
