package kreezerit.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQPetConfig {

    public static final String PET_CREATED_QUEUE = "petCreateQueue";
    public static final String PET_DELETED_QUEUE = "petDeleteQueue";
    public static final String PET_UPDATED_QUEUE = "petUpdateQueue";

    public static final String PET_RPC_QUEUE = "rpc.pet.queue";

    @Bean
    public Queue petRpcQueue() {
        return new Queue(PET_RPC_QUEUE, false);
    }

    @Bean
    public TopicExchange petExchange() {
        return new TopicExchange("rpc.pet.exchange");
    }

    @Bean
    public Binding bindingPetRpc() {
        return BindingBuilder
                .bind(petRpcQueue())
                .to(petExchange())
                .with("rpc.pet.#");
    }

    @Bean
    public Queue petCreatedQueue() {
        return new Queue(PET_CREATED_QUEUE);
    }

    @Bean
    public Queue petDeletedQueue() {
        return new Queue(PET_DELETED_QUEUE);
    }

    @Bean
    public Queue petUpdatedQueue() {
        return new Queue(PET_UPDATED_QUEUE);
    }
}
