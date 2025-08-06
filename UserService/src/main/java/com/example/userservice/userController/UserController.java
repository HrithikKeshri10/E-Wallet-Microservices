package com.example.userservice.userController;

import com.example.userservice.dto.UserRequestDTO;
import com.example.userservice.model.Users;
import com.example.userservice.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")

public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/addUpdate")
    public ResponseEntity<Users> addUpdate(@RequestBody @Validated UserRequestDTO userRequestDTO) throws JsonProcessingException {

        Users user = userService.addUpdate(userRequestDTO);
        // return userResponseDTO and not user

        if (user != null) {
            ResponseEntity response = new ResponseEntity(user, HttpStatus.OK);
            return response;
        }

        return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
