package com.elpollon.backend.config;

import com.elpollon.backend.domain.cart.Cart;
import com.elpollon.backend.domain.cart.CartRepository;
import com.elpollon.backend.domain.role.Role;
import com.elpollon.backend.domain.role.RoleRepository;
import com.elpollon.backend.domain.user.User;
import com.elpollon.backend.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository,
                      UserRepository userRepository,
                      CartRepository cartRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Role client = seedRole("CLIENTE");
        Role admin = seedRole("ADMIN");

        if (!userRepository.existsByUsername("admin")) {
            User adminUser = new User(
                    "admin",
                    "admin@elpollon.local",
                    passwordEncoder.encode("admin123"),
                    null,
                    admin
            );
            adminUser = userRepository.save(adminUser);
            cartRepository.save(new Cart(adminUser));
            log.warn("==========================================================");
            log.warn("Admin seed creado:  admin / admin123");
            log.warn("CAMBIAR ESTA CONTRASEÑA EN PRODUCCIÓN");
            log.warn("==========================================================");
        }
    }

    private Role seedRole(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role r = new Role();
            r.setName(name);
            return roleRepository.save(r);
        });
    }
}