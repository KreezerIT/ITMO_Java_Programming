package kreezerit.clientsrpc;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PetServiceRpcClient {

    private final RabbitTemplate rabbitTemplate;

    public String getOwnerIdByPetId(Long petId) {
        String correlationId = UUID.randomUUID().toString();

        MessageProperties props = new MessageProperties();
        props.setCorrelationId(Arrays.toString(correlationId.getBytes(StandardCharsets.UTF_8)));
        props.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);

        Message message = new Message(petId.toString().getBytes(StandardCharsets.UTF_8), props);

        Message response = rabbitTemplate.sendAndReceive("rpc.pet.ownerId.request", message);

        if (response == null) return null;

        return new String(response.getBody(), StandardCharsets.UTF_8);
    }
}
