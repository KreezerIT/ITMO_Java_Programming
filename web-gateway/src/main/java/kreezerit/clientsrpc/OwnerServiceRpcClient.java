package kreezerit.clientsrpc;

import kreezerit.dto.OwnerDto;
import kreezerit.dto.rpc.OwnerRequest;
import kreezerit.dto.rpc.OwnerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class OwnerServiceRpcClient {

    private final RabbitTemplate rabbitTemplate;

    public Long getOwnerIdByUsername(String username) {
        MessageProperties props = new MessageProperties();
        props.setContentType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN);

        Message message = new Message(username.getBytes(StandardCharsets.UTF_8), props);
        Message response = rabbitTemplate.sendAndReceive("rpc.owner.id.by.username", message);

        if (response == null) return null;

        String body = new String(response.getBody(), StandardCharsets.UTF_8);
        return Long.valueOf(body);
    }

    public Long createOwnerForUsername(String username) {
        return (Long) rabbitTemplate.convertSendAndReceive(
                "rpc.owner.exchange",
                "rpc.owner.create",
                username
        );
    }


    public OwnerDto getOwnerById(Long id) {
        OwnerRequest request = new OwnerRequest(id);
        OwnerResponse response = (OwnerResponse) rabbitTemplate.convertSendAndReceive(
                "clinic.direct", "owner.rpc", request
        );

        if (response == null || !response.success()) {
            throw new RuntimeException("Owner not found: " + id);
        }

        return response.owner();
    }
}
