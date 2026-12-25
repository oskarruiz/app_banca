package com.banco.productos.integration;

import com.banco.productos.adapter.in.rest.dto.ProductoRequestDTO;
import com.banco.productos.domain.model.Moneda;
import com.banco.productos.domain.model.TipoProducto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.listener.MessageListener;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.OracleContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests de integración para validar que los eventos Kafka se publican correctamente
 * cuando un producto es desactivado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@EmbeddedKafka(partitions = 1, topics = {"producto.desactivado"})
@DirtiesContext
class KafkaIntegrationTest {

    @Container
    static OracleContainer oracle = new OracleContainer("gvenzl/oracle-xe:21-slim")
            .withUsername("test_user")
            .withPassword("test_pass")
            .withReuse(true);

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", oracle::getJdbcUrl);
        registry.add("spring.datasource.username", oracle::getUsername);
        registry.add("spring.datasource.password", oracle::getPassword);
        registry.add("spring.flyway.url", oracle::getJdbcUrl);
        registry.add("spring.flyway.user", oracle::getUsername);
        registry.add("spring.flyway.password", oracle::getPassword);
    }

    @Test
    void debePublicarEventoKafkaAlDesactivarProducto() throws Exception {
        // Given - Configurar consumer de Kafka
        BlockingQueue<ConsumerRecord<String, String>> records = new LinkedBlockingQueue<>();
        
        Map<String, Object> consumerProps = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-group",
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class
        );

        DefaultKafkaConsumerFactory<String, String> consumerFactory = 
                new DefaultKafkaConsumerFactory<>(consumerProps);
        
        ContainerProperties containerProperties = new ContainerProperties("producto.desactivado");
        KafkaMessageListenerContainer<String, String> container = 
                new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        
        container.setupMessageListener((MessageListener<String, String>) records::add);
        container.start();
        
        ContainerTestUtils.waitForAssignment(container, embeddedKafkaBroker.getPartitionsPerTopic());

        // Given - Crear producto
        ProductoRequestDTO request = ProductoRequestDTO.builder()
                .codigo("PROD-KAFKA-001")
                .nombre("Producto Kafka Test")
                .tipo(TipoProducto.CUENTA_AHORROS)
                .descripcion("Test de evento Kafka")
                .tasaInteresAnual(new BigDecimal("3.0"))
                .montoMinimo(new BigDecimal("100000"))
                .moneda(Moneda.COP)
                .build();

        mockMvc.perform(post("/api/v1/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // When - Desactivar producto
        mockMvc.perform(patch("/api/v1/productos/PROD-KAFKA-001/desactivar"))
                .andExpect(status().isOk());

        // Then - Verificar que se publicó el evento
        ConsumerRecord<String, String> record = records.poll(10, TimeUnit.SECONDS);
        
        assertThat(record).isNotNull();
        assertThat(record.topic()).isEqualTo("producto.desactivado");
        assertThat(record.value()).contains("PROD-KAFKA-001");
        assertThat(record.value()).contains("codigoProducto");
        
        container.stop();
    }
}
