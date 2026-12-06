package ms_digitalfix_notify.listener;

import com.rabbitmq.client.Channel;
import ms_digitalfix_notify.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@ConditionalOnProperty(name="app.rabbit.dlq-log.enabled", havingValue="true")
public class DlqLogListener {
    private static final Logger log = LoggerFactory.getLogger(DlqLogListener.class);
    @RabbitListener(queues={RabbitMqConfig.EMAIL_DLQ, RabbitMqConfig.DISPATCH_DLQ, RabbitMqConfig.REPORT_DLQ},
                    containerFactory="rabbitListenerContainerFactory")
    public void registrar(Message mensaje, Channel channel) throws IOException {
        var props = mensaje.getMessageProperties();
        // Preserve the failed message in logs before acknowledging; bound size and remove line breaks.
        String cuerpo = new String(mensaje.getBody(), StandardCharsets.UTF_8)
                .replace('\n',' ').replace('\r',' ');
        if (cuerpo.length() > 2048) cuerpo = cuerpo.substring(0,2048) + " [truncado]";
        log.warn("DLQ RabbitMQ: cola={}, routingKey={}, x-death={}, payload={}",
                props.getConsumerQueue(), props.getReceivedRoutingKey(),
                props.getHeaders().get("x-death"), cuerpo);
        channel.basicAck(props.getDeliveryTag(), false);
    }
}
