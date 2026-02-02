package com.example.tiendaropa.api.repository;

import com.example.tiendaropa.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByRutAndPassword(String rut, String password);
    
    Optional<User> findByRut(String rut);
}
