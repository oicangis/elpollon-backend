package com.elpollon.backend.domain.cart;

import com.elpollon.backend.domain.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Relación elegida: @OneToOne con User.
 * Un usuario tiene como máximo UN carrito "activo" en el sistema actual
 * (no hay historial de carritos por usuario, se reutiliza el mismo hasta
 * convertirse en Order). Si en el futuro se quisiera historial de carritos
 * por usuario, habría que pasar a @ManyToOne y agregar un flag "active".
 *
 * createdAt: se inicializa con @PrePersist en lugar de @CreationTimestamp.
 * Razón: @PrePersist es JPA estándar y no acopla la entidad a Hibernate,
 * lo que mantiene la portabilidad y coincide con el estilo del resto del
 * proyecto (sin dependencias específicas del proveedor en el dominio).
 */
@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Cart() {}

    public Cart(User user) {
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    // Getters (createdAt sin setter: es inmutable)
    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}