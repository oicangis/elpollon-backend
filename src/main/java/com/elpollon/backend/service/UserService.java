package com.elpollon.backend.service;

import com.elpollon.backend.dto.auth.RegisterRequest;
import com.elpollon.backend.dto.user.UpdateUserRequest;
import com.elpollon.backend.domain.cart.Cart;
import com.elpollon.backend.domain.role.Role;
import com.elpollon.backend.domain.user.User;
import com.elpollon.backend.exception.ApiException;
import com.elpollon.backend.domain.cart.CartRepository;
import com.elpollon.backend.domain.role.RoleRepository;
import com.elpollon.backend.domain.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       CartRepository cartRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest req) {
        // Validaciones INDEPENDIENTES (corrige bug #2 del original)
        if (userRepository.existsByUsername(req.username())) {
            throw ApiException.conflict("Nombre de usuario en uso");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw ApiException.conflict("Correo ya registrado");
        }
        if (req.phone() != null && req.phone().length() > 8) {
            throw ApiException.badRequest("El teléfono no puede exceder 8 caracteres");
        }

        Role clientRole = roleRepository.findByName("CLIENTE")
                .orElseThrow(() -> ApiException.badRequest("Rol CLIENTE no configurado"));

        User user = new User(
        req.username(),
        req.email(),
        passwordEncoder.encode(req.password()),
        req.phone(),
        clientRole
        );

        user = userRepository.save(user);


        Cart cart = new Cart(user);
        cartRepository.save(cart);

        return user;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
    }

    @Transactional
    public User update(Long id, UpdateUserRequest req) {
        User user = findById(id); // lanza NotFound si no existe — corrige bug #3
        if (!user.getUsername().equals(req.username()) && userRepository.existsByUsername(req.username())) {
            throw ApiException.conflict("Nombre de usuario en uso");
        }
        if (!user.getEmail().equals(req.email()) && userRepository.existsByEmail(req.email())) {
            throw ApiException.conflict("Correo ya registrado");
        }
        if (req.phone() != null && req.phone().length() > 8) {
            throw ApiException.badRequest("El teléfono no puede exceder 8 caracteres");
        }
        Role role = roleRepository.findByName(req.role())
                .orElseThrow(() -> ApiException.badRequest("Rol inválido"));

        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPhone(req.phone());
        user.setRole(role);
        return user; // dirty checking
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        cartRepository.findByUserId(id).ifPresent(cartRepository::delete);
        userRepository.delete(user);
    }
}