package com.svr.portal.Controller;

import com.svr.portal.GlobalException.ResourceNotFoundException;
import com.svr.portal.DTO.UserRequest;
import com.svr.portal.DTO.UserResponse;
import com.svr.portal.Mapper.UserMapper;
import com.svr.portal.Model.User;
import com.svr.portal.Repository.UserRepository;
import com.svr.portal.Service.UserService;
import jakarta.validation.Valid;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {


    private final UserRepository userRepository;
    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);

    @Autowired
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/all")
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllUsers().stream().map(userMapper::UserToUserResponse).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getAllUsers(@PathVariable(name = "id") int userId) {
        UserResponse user = userMapper.UserToUserResponse(userRepository.findUserById(userId));
        if (user == null) {
            throw new ResourceNotFoundException("UserId with " + userId + " is invalid");
        }
        return ResponseEntity.ok().header("Something").body(user);
    }

    @PostMapping("/add")
    public ResponseEntity<UserResponse> addUser(@RequestBody @Valid UserRequest user) {
//        String message = userService.addUser(user);
        UserResponse userResponse = userMapper.UserToUserResponse(userRepository.saveUser(userMapper.UserRequestToUser(user)));
        if (userResponse == null) {
            throw new RuntimeException("User Request Body not correct");
        }
        return ResponseEntity.accepted().body(userResponse);
    }

    @PutMapping("/replace")
    public ResponseEntity<UserResponse> replceUser(@RequestParam int id, @RequestBody @Valid UserRequest user) {
        //     UserResponse userResponse = userService.replaceUserByID(id, user);
        userRepository.update(userMapper.UserRequestToUser(user));
        UserResponse userResponse = userMapper.UserToUserResponse(userRepository.findUserById(id));

        if (userResponse == null) {
            throw new ResourceNotFoundException("UserId with " + id + " is invalid");
        }
        return ResponseEntity.ok().header("Something").body(userResponse);
    }

    @PatchMapping("/update")
    public ResponseEntity<UserResponse> updateUser(@RequestParam int id, @RequestBody @Valid  UserRequest user) {
        //  UserResponse userResponse = userService.updateUserByID(id, user);
        User replaceUser = userMapper.UserRequestToUser(user);
        replaceUser.setId(id);
        userRepository.update(replaceUser);
        UserResponse userResponse = userMapper.UserToUserResponse(userRepository.findUserById(id));
        if (userResponse == null) {
            throw new ResourceNotFoundException("UserId with " + id + " is invalid");
        }
        return ResponseEntity.ok().header("Something").body(userResponse);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<UserResponse> deleteUser(@PathVariable int id) {
        // UserResponse userResponse = userService.deleteUserByUserId(id);
        UserResponse userResponse = userMapper.UserToUserResponse(userRepository.findUserById(id));
        if (userResponse == null) {
            throw new ResourceNotFoundException("UserId with " + id + " is invalid");
        }
        userRepository.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).header("Deleted").body(userResponse);
    }
}
