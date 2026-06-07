package com.example.rentvideo.service;

import com.example.rentvideo.dto.UserRegistrationDTO;
import com.example.rentvideo.dto.UserResponseDTO;
import com.example.rentvideo.exception.EmailAlreadyExistsException;
import com.example.rentvideo.model.Role;
import com.example.rentvideo.model.User;
import com.example.rentvideo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public UserResponseDTO registerUser(UserRegistrationDTO dto){
        if(repository.findByEmail(dto.getEmail()).isPresent()) throw new EmailAlreadyExistsException("EMail: "+dto.getEmail()+" is already present");

        Role role = dto.getRole()==null?Role.CUSTOMER:dto.getRole();
        User user = User.builder()
                .role(role)
                .email(dto.getEmail())
                .password(encoder.encode(dto.getPassword()))
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .build();
        User newuser = repository.save(user);
        return UserResponseDTO.builder()
                .id(newuser.getId())
                .firstName(newuser.getFirstName())
                .lastName(newuser.getLastName())
                .email(newuser.getEmail())
                .build();
    }
}
