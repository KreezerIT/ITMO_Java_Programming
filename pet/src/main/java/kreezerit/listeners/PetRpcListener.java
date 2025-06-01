package kreezerit.listeners;

import com.fasterxml.jackson.databind.ObjectMapper;
import kreezerit.dto.PetDto;
import kreezerit.rabbitmq.RabbitMQPetConfig;
import kreezerit.service.PetService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class PetRpcListener {

    private final PetService petService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PetRpcListener(PetService petService) {
        this.petService = petService;
    }

    @RabbitListener(queues = RabbitMQPetConfig.PET_RPC_QUEUE)
    public Object handleRpcPetMessages(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        return switch (routingKey) {
            case "rpc.pet.create" -> handleCreate(payload);
            case "rpc.pet.update" -> handleUpdate(payload);
            case "rpc.pet.delete" -> handleDelete(payload);
            default -> {
                System.out.println("Unsupported routing key: " + routingKey);
                yield null;
            }
        };
    }

    private Long handleCreate(String json) {
        PetDto dto = objectMapper.readValue(json, PetDto.class);
        return petService.createPet(dto).getId();
    }

    private boolean handleUpdate(String json) {
        PetDto dto = objectMapper.readValue(json, PetDto.class);
        return petService.updatePet(dto);
    }

    private boolean handleDelete(String idStr) {
        Long id = Long.parseLong(idStr);
        return petService.deletePetById(id);
    }
}
