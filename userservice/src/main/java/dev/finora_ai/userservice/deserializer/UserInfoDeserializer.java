package dev.finora_ai.userservice.deserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.finora_ai.userservice.entities.UserInfoDto;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.errors.SerializationException;
public class UserInfoDeserializer implements Deserializer<UserInfoDto> {
    public UserInfoDto deserialize(String topic, byte[] data) {
        if (data == null) return null;
        try { return new ObjectMapper().readValue(data, UserInfoDto.class); }
        catch (Exception e) { throw new SerializationException("Invalid user event", e); }
    }
}
