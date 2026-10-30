package com.learnStore.store.controllers;

import com.learnStore.store.config.JwtConfig;
import com.learnStore.store.dto.JwtResponse;
import com.learnStore.store.dto.LoginRequest;
import com.learnStore.store.dto.UserDto;
import com.learnStore.store.mappers.UserMapper;
import com.learnStore.store.repositories.UserRepository;
import com.learnStore.store.services.JwtService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final UserMapper userMapper;
    private final UserRepository userRepository;


    @GetMapping("/me")
    public ResponseEntity<UserDto> me(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var userId  = (Long)authentication.getPrincipal();
        var user = userRepository.findById(userId).orElseThrow(()-> new UsernameNotFoundException("Invalid User Id"));
        var userDto = userMapper.toDto(user);
        return ResponseEntity.ok(userDto);
    }


    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
            ){


       authenticationManager.authenticate(
               new UsernamePasswordAuthenticationToken(
                       request.getEmail(),
                       request.getPassword()
               )
       );

       var user = userRepository.findByEmail(
               request.getEmail())
               .orElseThrow(
                       ()-> new UsernameNotFoundException("Invalid email found")
               );

       var accessToken = jwtService.generateAccessToken(user);
       var refreshToken = jwtService.generateRefreshToken(user);

       var cookie = new Cookie("refreshToken", refreshToken.toString());
       cookie.setHttpOnly(true);
       cookie.setPath("/auth/refresh");
       cookie.setSecure(false);
       cookie.setMaxAge(jwtConfig.getRefreshTokenExpiration());
       response.addCookie(cookie);
       return ResponseEntity.status(HttpStatus.OK).body(new JwtResponse(accessToken.toString()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(
            @CookieValue(value = "refreshToken") String refreshToken
    ){
        var jwt = jwtService.parseToken(refreshToken);
        if(jwt == null || jwt.isExpired()){
            return  ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var user =userRepository.findById(jwt.getUserId()).orElseThrow();
        var accessToken = jwtService.generateAccessToken(user);
        return ResponseEntity.status(HttpStatus.OK).body(new JwtResponse(accessToken.toString()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Void> handleBadCredentialsException(){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
