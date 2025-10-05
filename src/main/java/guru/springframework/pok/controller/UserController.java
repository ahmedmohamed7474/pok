package guru.springframework.pok.controller;

import Entities.User;
import Entities.Role;
import DTO.UserDto;
import DTO.AuthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import Security.JwtService;

import java.util.List;
import Service.UserService;
@RestController
@RequestMapping("api/")
public class UserController {
    @Autowired
    private UserService userService;
    // PasswordEncoder لم يعد مطلوباً هنا مباشرة
    @Autowired
    private JwtService jwtService;
    @Autowired
    private AuthenticationManager authenticationManager;
    // Define your endpoints here
    @PostMapping("register")
    public UserDto registerUser(@RequestBody User user) {
        if (userService.userExists(user.getUsername())) {
            throw new RuntimeException("User already exists");
        }
        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }
        return userService.registerUser(user);

    }
    @GetMapping("users")
    public List<UserDto> getUsers() {
        return userService.getAllUsers();
    }
    @GetMapping("users/{id}")
    public UserDto getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    @PutMapping("users/{id}")
    public UserDto updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        return userService.updateUser(id, userDto);
    }
    @DeleteMapping("users/{id}")
    public void deleteUserById(@PathVariable Long id) {
        userService.deleteUser(id);
    }
    @PostMapping("login")
    public AuthResponse login(@RequestBody User user) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
        );
        User existingUser = userService.getUserByUsername(user.getUsername());
        String access = jwtService.generateAccessToken(existingUser.getUsername(), java.util.Map.of("role", existingUser.getRole() == null ? "USER" : existingUser.getRole().name()));
        String refresh = jwtService.generateRefreshToken(existingUser.getUsername());
        return new AuthResponse(access, refresh, "Bearer");
    }

    @PostMapping("logout")
    public java.util.Map<String, String> logout() {
        // على مستوى السيرفر لا نخزن الجلسة (stateless). يمكن للعميل فقط حذف التخزين المحلي/الجلسة.
        return java.util.Map.of("message", "Logged out. Remove tokens from storage.");
    }

    @PostMapping("refresh")
    public AuthResponse refresh(@RequestBody java.util.Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        String username = jwtService.extractUsername(refreshToken);
        User existingUser = userService.getUserByUsername(username);
        if (existingUser == null || !jwtService.isTokenValid(refreshToken, username)) {
            throw new RuntimeException("Invalid refresh token");
        }
        String access = jwtService.generateAccessToken(username, java.util.Map.of("role", existingUser.getRole() == null ? "USER" : existingUser.getRole().name()));
        return new AuthResponse(access, refreshToken, "Bearer");
    }

}
