package kreezerit.MessageSenders;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageSender {

    private RabbitTemplate rabbitTemplate;

    public void sendToQueue (String queue, String message) {
        rabbitTemplate.convertAndSend(queue,message);
    }
}
