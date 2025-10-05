package Service;
import DTO.UserDto;
import Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import Entities.User;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserRepository UserRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean userExists(String username) {
        return UserRepository.findByUsername(username).isPresent();
    }

    public UserDto registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = UserRepository.save(user);
        return convertToDto(savedUser);
    }

    public UserDto convertToDto(User user) {
        return new UserDto(user.getId(), user.getUsername());
    }

    public User convertToEntity(UserDto userDto) {
        User user = new User();
        user.setId(userDto.getId());
        user.setUsername(userDto.getUsername());
        return user;
    }

    public List<UserDto> getAllUsers() {
        return UserRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public User getUserByUsername(String username) {
        return UserRepository.findByUsername(username).orElse(null);
    }

    public UserDto getUserById(Long id) {
        return UserRepository.findById(id)
                .map(this::convertToDto)
                .orElse(null);
    }

    public UserDto updateUser(Long id, UserDto updatedUserDto) {
        return UserRepository.findById(id).map(user -> {
            user.setUsername(updatedUserDto.getUsername());
            return UserRepository.save(user);
        }).map(this::convertToDto).orElse(null);
    }

    public void deleteUser(Long id) {
        UserRepository.deleteById(id);
    }
}

