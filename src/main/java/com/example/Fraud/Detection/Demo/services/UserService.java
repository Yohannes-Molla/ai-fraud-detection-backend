package com.example.Fraud.Detection.Demo.services;

import com.example.Fraud.Detection.Demo.dto.Role;
import com.example.Fraud.Detection.Demo.dto.request.UserRequest;
import com.example.Fraud.Detection.Demo.dto.response.UserResponse;
import com.example.Fraud.Detection.Demo.model.User;
import com.example.Fraud.Detection.Demo.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(UserRequest userRequest) {
        return mapUserToResponse(userRepository.save(mapUserRequestToUser(userRequest)));
    }

    public UserResponse getUser(String username) {
        return mapUserToResponse(userRepository.findByUsername(username).get());
    }

    private UserResponse mapUserToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .lastName(user.getLastName())
                .username(user.getUsername())
                .role(Role.valueOf(user.getRole()))
                .phoneNumber(user.getPhoneNumber())
                .build();
    }

    private User mapUserRequestToUser(UserRequest userRequest) {
        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setMiddleName(userRequest.getMiddleName());
        user.setLastName(userRequest.getLastName());
        user.setUsername(userRequest.getUsername());
        user.setRole(userRequest.getRole().name());
        user.setPhoneNumber(userRequest.getPhoneNumber());

        user.setEncryptedPassword(new BCryptPasswordEncoder().encode(userRequest.getPassword()));
        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).get();
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority(user.getRole()));
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getEncryptedPassword(), true,
                true, true, true, authorities);
    }

}
