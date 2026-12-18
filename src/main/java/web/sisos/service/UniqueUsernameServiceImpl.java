package web.sisos.service;

import org.springframework.stereotype.Service;

import web.sisos.dto.user.UserCreateRequest;
import web.sisos.repository.UserRepository;

@Service
public class UniqueUsernameServiceImpl implements UniqueUsernameService {

    private final UserRepository userRepository;

    public UniqueUsernameServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
        if (value == null)
            return true;

        String username = (String) value;

        if (rootObject instanceof UserCreateRequest) {
            return !userRepository.existsByUsernameIgnoreCase(username);
        }

        throw new UnsupportedOperationException(
                "Unique username validation not supported for: " + rootObject.getClass().getName());
    }

}
