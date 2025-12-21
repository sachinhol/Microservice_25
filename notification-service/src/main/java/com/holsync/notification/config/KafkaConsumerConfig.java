package com.holsync.notification.config;

import com.holsync.notification.exceptions.NotRetryableException;
import com.holsync.notification.exceptions.RetryableException;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    @Autowired
    Environment environment;

    @Bean
    public ConsumerFactory<String,Object> consumerFactory(){
        Map<String,Object> config = new HashMap<>();
        // Server Address
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, environment.getProperty("spring.kafka.bootstrap-servers"));
        config.put(ConsumerConfig.GROUP_ID_CONFIG, environment.getProperty("group-id"));

        // Deserializers
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        // Value ke liye ErrorHandlingDeserializer best hai taaki agar JSON galat aaye toh app crash na ho
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        // 👇👇 YE LINE ADD KARO (ISKE BINA YAML WALA IGNORE HO RAHA HAI) 👇👇
        config.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        // JSON Specific Settings
        config.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        config.put(JsonDeserializer.TRUSTED_PACKAGES, "com.holsync.*"); // 👈 Tumhara package name yahan aayega
        // TYPE MAPPING (Ye hai asli jadibooti)
        // Format: "ProducerClassFullName:ConsumerClassFullName"
        String typeMapping = "com.holsync.student.event.StudentPlacedEvent:com.holsync.notification.event.StudentPlacedEvent";
        config.put(JsonDeserializer.TYPE_MAPPINGS, typeMapping);

        // 3. Default type set kar do (Backup ke liye)
        config.put(JsonDeserializer.VALUE_DEFAULT_TYPE, "com.holsync.notification.event.StudentPlacedEvent");
        return new DefaultKafkaConsumerFactory<>(config);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        factory.setCommonErrorHandler(defaultErrorHandler(deadLetterPublishingRecoverer(kafkaTemplate(producerFactory()))));
        return factory;
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
    @Bean
    public DefaultErrorHandler defaultErrorHandler(DeadLetterPublishingRecoverer deadLetterPublishingRecoverer){
        // 1. FixedBackOff: 1000ms (1 sec) ka gap, aur total 2 Retries (Total 3 attempts)
        FixedBackOff fixedBackOff= new FixedBackOff(3000L,2);

        DefaultErrorHandler defaultErrorHandler = new DefaultErrorHandler(deadLetterPublishingRecoverer,fixedBackOff);
        defaultErrorHandler.addNotRetryableExceptions(NotRetryableException.class);
        defaultErrorHandler.addRetryableExceptions(RetryableException.class);

        // 2. Abhi hum sirf retry setup kar rahe hain (DLT Recoverer agle step mein aayega)
        return defaultErrorHandler;
    }

    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(KafkaTemplate<String,Object>kafkaTemplate){
        // Ye fail huye message ko "topic-name.DLT" par bhej dega
        return new DeadLetterPublishingRecoverer(kafkaTemplate);
    }

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(org.apache.kafka.clients.producer.ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                environment.getProperty("spring.kafka.bootstrap-servers"));
        config.put(org.apache.kafka.clients.producer.ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                org.apache.kafka.common.serialization.StringSerializer.class);
        config.put(org.apache.kafka.clients.producer.ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                org.springframework.kafka.support.serializer.JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(config);
    }
}
