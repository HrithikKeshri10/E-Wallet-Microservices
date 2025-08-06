package com.example.userservice.dto;

import com.example.userservice.model.UserIdentifier;
import com.example.userservice.model.Users;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter

public class UserRequestDTO {

    private String name;
    private String contact;

    @NotBlank(message = "email should not be blank")
    private String email;

    private String address;

    @NotNull(message = "userIdentifier will be required")
    private UserIdentifier userIdentifier;

    @NotBlank(message = "userIdentifier will be required")
    private String userIdentifierValue;

    @NotBlank(message = "password should not be blank")
    private String password;

    public Users toUser() {
        return Users.builder().
                name(this.name).
                email(this.email).
                phoneNo(this.contact).
                address(this.address).
                identifier(this.userIdentifier).
                userIdentifierValue(this.userIdentifierValue).
                password(this.password).
                enabled(true).
                accountNonExpired(true).
                accountNonLocked(true).
                credentialsNonExpired(true).
                build();
    }
}
