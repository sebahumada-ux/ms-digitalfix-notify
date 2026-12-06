package ms_digitalfix_notify.dto;
public record OrdenKafkaEvento(String eventId, Long workOrderId, Long clienteId,
                              String estado, Long tecnicoId, String timestamp) {}
