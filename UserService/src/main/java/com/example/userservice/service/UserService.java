package com.example.userservice.service;

import com.example.userservice.dto.UserRequestDTO;
import com.example.userservice.model.Users;
import com.example.userservice.repository.UserRepo;
import com.example.utilities.CommonConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${user.Authority}")
    private String userAuthority;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public Users addUpdate(UserRequestDTO userRequestDTO) throws JsonProcessingException {

        Users user = userRequestDTO.toUser();
        user.setAuthorities(userAuthority);
        user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));

        Users userFromDB = userRepo.findByEmail(userRequestDTO.getEmail());
        JSONObject jsonObject = new JSONObject();

        if (userFromDB == null) {
            jsonObject.put(CommonConstants.NEW_USER, true);
        }
        user =  userRepo.save(user);
        jsonObject.put(CommonConstants.USER_CONTACT, user.getPhoneNo());
        jsonObject.put(CommonConstants.USER_EMAIL, user.getEmail());
        jsonObject.put(CommonConstants.USER_IDENTIFIER, user.getIdentifier());
        jsonObject.put(CommonConstants.USER_NAME, user.getName());
        jsonObject.put(CommonConstants.USER_IDENTIFIER_VALUE, user.getUserIdentifierValue());
        jsonObject.put(CommonConstants.USER_ID, user.getId());

        kafkaTemplate.send(CommonConstants.USER_ALTERATION_TOPIC,objectMapper.writeValueAsString(jsonObject));
        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Users user = userRepo.findByEmail(username);
        return user;
    }
}