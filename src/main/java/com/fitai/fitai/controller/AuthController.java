package com.fitai.fitai.controller;

import com.fitai.fitai.dto.LoginRequest;
import com.fitai.fitai.dto.RegisterRequest;
import com.fitai.fitai.dto.UserResponse;
import com.fitai.fitai.service.LoginAttemptService;
import com.fitai.fitai.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

   private final UserService userService;
   private final AuthenticationManager authenticationManager;
   private final LoginAttemptService loginAttemptService;
   private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

   @PostMapping("/register")
   public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
      return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
   }

   @PostMapping("/login")
   public UserResponse login(@Valid @RequestBody LoginRequest request,
                             HttpServletRequest httpRequest,
                             HttpServletResponse httpResponse) {
      loginAttemptService.checkNotBlocked(request.username());

      Authentication authentication;
      try {
         authentication = authenticationManager.authenticate(
                 new UsernamePasswordAuthenticationToken(request.username(), request.password()));
      } catch (BadCredentialsException ex) {
         loginAttemptService.loginFailed(request.username());
         throw ex;
      }

      loginAttemptService.loginSucceeded(request.username());

      if (httpRequest.getSession(false) != null) {
         httpRequest.changeSessionId();
      }

      SecurityContext context = SecurityContextHolder.createEmptyContext();
      context.setAuthentication(authentication);
      SecurityContextHolder.setContext(context);
      securityContextRepository.saveContext(context, httpRequest, httpResponse);

      return userService.getByUsername(authentication.getName());
   }
}