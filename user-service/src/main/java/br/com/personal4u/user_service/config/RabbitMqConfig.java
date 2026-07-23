package br.com.personal4u.user_service.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class RabbitMqConfig {

  public static final String EXCHANGE         = "personal4u.events";
  public static final String USER_CREATED_Q   = "user-service.user-created";
  public static final String USER_CREATED_KEY = "user.created";

  @Bean
  public TopicExchange eventsExchange() {
    return new TopicExchange(EXCHANGE, true, false);
  }

  @Bean
  public Queue userCreatedQueue() {
    return QueueBuilder.durable(USER_CREATED_Q).build();
  }

  @Bean
  public Binding userCreatedBinding(Queue userCreatedQueue, TopicExchange eventsExchange) {
    return BindingBuilder.bind(userCreatedQueue)
        .to(eventsExchange)
        .with(USER_CREATED_KEY);
  }

  /** ObjectMapper isolado para o RabbitMQ — nao interfere no ObjectMapper do Spring MVC. */
  @Bean
  public ObjectMapper rabbitObjectMapper() {
    return new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
  }

  /**
   * ClassMapper explicito — mapeia a routing key para o record local,
   * evitando a exigencia do header __TypeId__ com o FQCN do auth-service.
   */
  @Bean
  public DefaultClassMapper classMapper() {
    DefaultClassMapper mapper = new DefaultClassMapper();
    mapper.setIdClassMapping(Map.of(
        USER_CREATED_KEY,
        br.com.personal4u.user_service.application.event.UserCreatedEvent.class
    ));
    mapper.setTrustedPackages("br.com.personal4u.*");
    return mapper;
  }

  @Bean
  public Jackson2JsonMessageConverter messageConverter(DefaultClassMapper classMapper) {
    Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(rabbitObjectMapper());
    converter.setClassMapper(classMapper);
    return converter;
  }

  @Bean
  public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
      ConnectionFactory connectionFactory,
      Jackson2JsonMessageConverter converter
  ) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setMessageConverter(converter);
    return factory;
  }
}
