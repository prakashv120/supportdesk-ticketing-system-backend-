package com.supportdesk.service;

import org.springframework.stereotype.Service;

import com.supportdesk.model.User;
import com.supportdesk.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }
}
