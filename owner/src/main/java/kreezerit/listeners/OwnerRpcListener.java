package kreezerit.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import kreezerit.dto.OwnerDto;
import kreezerit.rabbitmq.RabbitMQOwnerConfig;
import kreezerit.service.OwnerService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class OwnerRpcListener {

    private final OwnerService ownerService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OwnerRpcListener(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @RabbitListener(queues = RabbitMQOwnerConfig.OWNER_RPC_QUEUE)
    public Object handleRpcOwnerMessages(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        return switch (routingKey) {
            case "rpc.owner.create" -> handleCreate(payload);
            case "rpc.owner.update" -> handleUpdate(payload);
            case "rpc.owner.delete" -> handleDelete(payload);
            default -> {
                System.out.println("Unsupported routing key: " + routingKey);
                yield null;
            }
        };
    }

    private Long handleCreate(String username) {
        OwnerDto dto = new OwnerDto();
        dto.setName(username);
        return ownerService.createOwner(dto).getId();
    }

    private boolean handleUpdate(String data) {
        OwnerDto dto = objectMapper.readValue(data, OwnerDto.class);
        return ownerService.updateOwner(dto);
    }

    private boolean handleDelete(String idStr) {
        Long id = Long.parseLong(idStr);
        return ownerService.deleteOwnerById(id);
    }
}
