package com.example.tiendaropa.api.service;

import com.example.tiendaropa.api.entity.User;
import com.example.tiendaropa.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    public Optional<User> getUserByRut(String rut) {
        return userRepository.findByRut(rut);
    }
    
    public Optional<User> login(String rut, String password) {
        return userRepository.findByRutAndPassword(rut, password);
    }
    
    @Transactional
    public User createUser(User user) {
        return userRepository.save(user);
    }
    
    @Transactional
    public User updateUser(String rut, User userDetails) {
        User user = userRepository.findById(rut)
                .orElseThrow(() -> new RuntimeException("User not found with RUT: " + rut));
        
        user.setUsername(userDetails.getUsername());
        user.setPassword(userDetails.getPassword());
        user.setIsManager(userDetails.getIsManager());
        
        return userRepository.save(user);
    }
    
    @Transactional
    public void deleteUser(String rut) {
        userRepository.deleteById(rut);
    }
}
