package com.learnStore.store.authentication;

import com.learnStore.store.users.User;
import com.learnStore.store.users.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class AuthService {
    UserRepository userRepository;
    public User getCurrentUser(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId  = (Long)authentication.getPrincipal();
        return userRepository.findById(userId).orElseThrow(()-> new UsernameNotFoundException("Invalid User Id"));

    }
}
