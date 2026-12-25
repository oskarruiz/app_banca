package com.banco.productos.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Configuración de Kafka
 */
@Configuration
public class KafkaConfig {

    @Value("${kafka.topic.producto-desactivado}")
    private String topicProductoDesactivado;

    @Bean
    public NewTopic productoDesactivadoTopic() {
        return TopicBuilder.name(topicProductoDesactivado)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
