package dev.finora_ai.authservice.serializer;
import dev.finora_ai.authservice.model.UserInfoDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.errors.SerializationException;
import java.util.LinkedHashMap;
public class UserInfoSerializer implements Serializer<UserInfoDto> {
    public byte[] serialize(String topic, UserInfoDto data) {
        if (data == null) return null;
        var event = new LinkedHashMap<String,Object>();
        event.put("user_id", data.getUserId());
        event.put("first_name", data.getFirstName());
        event.put("last_name", data.getLastName());
        event.put("phone_number", data.getPhoneNumber());
        event.put("email", data.getEmail());
        event.put("profile_pic", data.getProfilePic());
        try { return new ObjectMapper().writeValueAsBytes(event); }
        catch (Exception e) { throw new SerializationException("Cannot serialize user event", e); }
    }
}
