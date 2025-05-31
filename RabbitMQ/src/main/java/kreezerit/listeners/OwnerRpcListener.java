package kreezerit.listeners;


import kreezerit.dto.OwnerDto;
import kreezerit.service.OwnerService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class OwnerRpcListener {

    private final OwnerService ownerService;

    public OwnerRpcListener(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @RabbitListener(queues = "rpc.owner")
    public void handleRpcOwnerMessages(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        switch (routingKey) {
            case "rpc.owner.create" -> handleCreate(payload);
            case "rpc.owner.update" -> handleUpdate(payload);
            case "rpc.owner.delete" -> handleDelete(payload);
            default -> System.out.println("Unsupported routing key: " + routingKey);
        }
    }

    private void handleCreate(String username) {
        OwnerDto dto = new OwnerDto();
        dto.setName(username);
        ownerService.createOwner(dto);
    }

    private void handleUpdate(String data) {
    }

    private void handleDelete(String id) {
    }
}

