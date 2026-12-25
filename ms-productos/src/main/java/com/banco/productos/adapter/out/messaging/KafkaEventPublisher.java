package com.banco.productos.adapter.out.messaging;

import com.banco.productos.adapter.out.messaging.event.ProductoDesactivadoEvent;
import com.banco.productos.domain.model.Producto;
import com.banco.productos.domain.port.out.EventPublisherPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

/**
 * Adaptador Kafka que implementa el puerto de publicación de eventos
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaEventPublisher implements EventPublisherPort {

    private final KafkaTemplate<String, ProductoDesactivadoEvent> kafkaTemplate;

    @Value("${kafka.topic.producto-desactivado}")
    private String topicProductoDesactivado;

    @Override
    public void publicarProductoDesactivado(Producto producto) {
        String correlationId = MDC.get("correlationId");
        
        ProductoDesactivadoEvent event = ProductoDesactivadoEvent.crear(
                producto.getCodigo(),
                producto.getNombre(),
                producto.getTipo().name(),
                correlationId
        );

        log.info("Publicando evento ProductoDesactivado para producto: {} [eventId: {}]",
                producto.getCodigo(), event.getEventId());

        CompletableFuture<SendResult<String, ProductoDesactivadoEvent>> future =
                kafkaTemplate.send(topicProductoDesactivado, producto.getCodigo(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Evento publicado exitosamente - topic: {}, partition: {}, offset: {}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("Error publicando evento para producto: {}", producto.getCodigo(), ex);
            }
        });
    }
}
