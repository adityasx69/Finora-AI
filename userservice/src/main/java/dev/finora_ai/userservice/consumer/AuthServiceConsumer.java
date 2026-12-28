package dev.finora_ai.userservice.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.finora_ai.userservice.entities.UserInfoDto;
import dev.finora_ai.userservice.repository.UserRepository;
import dev.finora_ai.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceConsumer
{

    @Autowired
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "${spring.kafka.topic-json.name}", groupId = "${spring.kafka.consumer.group-id}")
    public void listen(UserInfoDto eventData) {
        userService.createOrUpdateUser(eventData);
    }

}
