package kreezerit.config;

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
public class RabbitMQConfig {

    public static final String OWNER_CREATED_QUEUE = "ownerCreateQueue";
    public static final String OWNER_DELETED_QUEUE = "ownerDeleteQueue";
    public static final String OWNER_UPDATED_QUEUE = "ownerUpdateQueue";

    public static final String PET_CREATED_QUEUE = "petCreateQueue";
    public static final String PET_DELETED_QUEUE = "petDeleteQueue";
    public static final String PET_UPDATED_QUEUE = "petUpdateQueue";

    public static final String USER_CREATED_QUEUE = "userCreateQueue";
    public static final String USER_DELETED_QUEUE = "userDeleteQueue";
    public static final String USER_UPDATED_QUEUE = "userUpdateQueue";

    public static final String FRIENDSHIP_CREATED_QUEUE = "friendshipCreateQueue";
    public static final String FRIENDSHIP_DELETED_QUEUE = "friendshipDeleteQueue";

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

    @Bean public Queue petCreatedQueue() { return new Queue(PET_CREATED_QUEUE); }
    @Bean public Queue petDeletedQueue() { return new Queue(PET_DELETED_QUEUE); }
    @Bean public Queue petUpdatedQueue() { return new Queue(PET_UPDATED_QUEUE); }

    @Bean public Queue userCreatedQueue() { return new Queue(USER_CREATED_QUEUE); }
    @Bean public Queue userDeletedQueue() { return new Queue(USER_DELETED_QUEUE); }
    @Bean public Queue userUpdatedQueue() { return new Queue(USER_UPDATED_QUEUE); }

    @Bean public Queue friendshipCreatedQueue() { return new Queue(FRIENDSHIP_CREATED_QUEUE); }
    @Bean public Queue friendshipDeletedQueue() { return new Queue(FRIENDSHIP_DELETED_QUEUE); }
}
