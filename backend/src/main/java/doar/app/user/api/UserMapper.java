package doar.app.user.api;

import doar.app.user.api.dto.UserDTO;
import doar.app.user.domain.User;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {
    UserDTO toDto(User user);
}