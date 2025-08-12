package com.taskguard.service;

import com.taskguard.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

public interface UserService extends UserDetailsService {

    User createUser(User user);
    
    User updateUser(Long id, User userDetails);
    
    void deleteUser(Long id);
    
    Optional<User> getUserById(Long id);
    
    Optional<User> getUserByUsername(String username);
    
    Optional<User> getUserByEmail(String email);
    
    List<User> getAllUsers();
    
    List<User> getActiveUsers();
    
    List<User> getUsersByRole(String roleName);
    
    User addRoleToUser(Long userId, String roleName);
    
    User removeRoleFromUser(Long userId, String roleName);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
}
