package kreezerit.rabbitmq;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.DirectExchange;

@Configuration
public class RabbitMQOwnerConfig {

    public static final String OWNER_CREATED_QUEUE = "ownerCreateQueue";
    public static final String OWNER_DELETED_QUEUE = "ownerDeleteQueue";
    public static final String OWNER_UPDATED_QUEUE = "ownerUpdateQueue";

    public static final String OWNER_RPC_QUEUE = "rpc.owner.queue";

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter
    ) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue ownerRpcQueue() {
        return new Queue(OWNER_RPC_QUEUE, false);
    }

    @Bean
    public TopicExchange ownerExchange() {
        return new TopicExchange("rpc.owner.exchange");
    }

    @Bean
    public Binding bindingCreate() {
        return BindingBuilder
                .bind(ownerRpcQueue())
                .to(ownerExchange())
                .with("rpc.owner.#");
    }

    @Bean public Queue ownerCreatedQueue() { return new Queue(OWNER_CREATED_QUEUE); }
    @Bean public Queue ownerDeletedQueue() { return new Queue(OWNER_DELETED_QUEUE); }
    @Bean public Queue ownerUpdatedQueue() { return new Queue(OWNER_UPDATED_QUEUE); }

}
