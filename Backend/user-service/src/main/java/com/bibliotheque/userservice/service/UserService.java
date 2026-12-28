package com.bibliotheque.userservice.service;

import com.bibliotheque.userservice.config.RabbitMQConfig;
import com.bibliotheque.userservice.dto.*;
import com.bibliotheque.userservice.entity.Role;
import com.bibliotheque.userservice.entity.User;
import com.bibliotheque.userservice.exception.*;
import com.bibliotheque.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RabbitTemplate rabbitTemplate;

    public UserResponse create(CreateUserRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new DuplicateEmailException("Email déjà utilisé : " + req.email());
        }
        User user = User.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .role(req.role() != null ? req.role() : Role.ETUDIANT)
                .build();
        User saved = userRepository.save(user);
        rabbitTemplate.convertAndSend(RabbitMQConfig.USER_QUEUE,
                new UserNotificationDTO(saved.getId(), saved.getEmail(),
                        "Bienvenue " + saved.getFirstName() + " : votre compte a été créé."));
        return UserResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) { return UserResponse.from(findOrThrow(id)); }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse update(Long id, UpdateUserRequest req) {
        User user = findOrThrow(id);
        if (!user.getEmail().equals(req.email()) && userRepository.existsByEmail(req.email())) {
            throw new DuplicateEmailException("Email déjà utilisé : " + req.email());
        }
        user.setFirstName(req.firstName());
        user.setLastName(req.lastName());
        user.setEmail(req.email());
        if (req.password() != null && !req.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(req.password()));
        }
        if (req.role() != null) user.setRole(req.role());
        return UserResponse.from(userRepository.save(user));
    }

    public void delete(Long id) { userRepository.delete(findOrThrow(id)); }

    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new InvalidCredentialsException("Email ou mot de passe incorrect"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Email ou mot de passe incorrect");
        }
        return UserResponse.from(user);
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + id));
    }
}