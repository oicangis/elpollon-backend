package com.elpollon.backend.service;

import com.elpollon.backend.domain.cart.Cart;
import com.elpollon.backend.domain.cart.CartRepository;
import com.elpollon.backend.domain.cartitem.CartItem;
import com.elpollon.backend.domain.cartitem.CartItemRepository;
import com.elpollon.backend.domain.order.Order;
import com.elpollon.backend.domain.order.OrderRepository;
import com.elpollon.backend.domain.orderitem.OrderItem;
import com.elpollon.backend.domain.orderitem.OrderItemRepository;
import com.elpollon.backend.domain.product.Product;
import com.elpollon.backend.domain.product.ProductRepository;
import com.elpollon.backend.dto.cart.AddToCartRequest;
import com.elpollon.backend.dto.cart.CartItemResponse;
import com.elpollon.backend.dto.cart.CartResponse;
import com.elpollon.backend.dto.order.OrderItemResponse;
import com.elpollon.backend.dto.order.OrderResponse;
import com.elpollon.backend.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository,
                       OrderRepository orderRepository,
                       OrderItemRepository orderItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        Cart cart = findCartByUser(userId);
        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse addItem(Long userId, AddToCartRequest req) {
        Cart cart = findCartByUser(userId);
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado"));

        // Si ya hay un CartItem de este producto, se hace merge en lugar de
        // crear un duplicado. Corrige conceptualmente el bug #7 del original
        // (que creaba una fila nueva por cada add, incluso del mismo producto).
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        CartItem existing = items.stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        int newTotalQty = (existing != null ? existing.getQuantity() : 0) + req.quantity();
        if (product.getQuantity() < newTotalQty) {
            throw ApiException.conflict(
                    "Stock insuficiente para '" + product.getName()
                            + "'. Disponible: " + product.getQuantity()
                            + ", solicitado: " + newTotalQty);
        }

        if (existing != null) {
            existing.setQuantity(newTotalQty); // dirty checking
        } else {
            cartItemRepository.save(new CartItem(cart, product, req.quantity()));
        }

        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        Cart cart = findCartByUser(userId);
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Ítem no encontrado en el carrito"));

        // Ownership check: no puedes borrar un ítem de otro carrito.
        if (!item.getCart().getId().equals(cart.getId())) {
            throw ApiException.forbidden("El ítem no pertenece a tu carrito");
        }

        cartItemRepository.delete(item);
        return buildCartResponse(cart);
    }

    @Transactional
    public OrderResponse checkout(Long userId) {
        Cart cart = findCartByUser(userId);
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        if (items.isEmpty()) {
            throw ApiException.conflict("El carrito está vacío");
        }

        // 1. Re-validar stock (puede haber cambiado desde que se añadió al carrito)
        for (CartItem item : items) {
            Product p = item.getProduct();
            if (p.getQuantity() < item.getQuantity()) {
                throw ApiException.conflict(
                        "Stock insuficiente para '" + p.getName()
                                + "'. Disponible: " + p.getQuantity()
                                + ", en carrito: " + item.getQuantity());
            }
        }

        // 2. Calcular total con precios actuales
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // 3. Crear la Order (snapshot: si el producto cambia de precio
        //    después, este pedido mantiene el precio pagado).
        Order order = orderRepository.save(new Order(cart.getUser(), total));

        // 4. Crear los OrderItem + descontar stock
        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (CartItem item : items) {
            Product p = item.getProduct();
            BigDecimal unitPrice = p.getPrice();
            int qty = item.getQuantity();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(qty));

            orderItemRepository.save(new OrderItem(order, p.getName(), unitPrice, qty));
            itemResponses.add(new OrderItemResponse(p.getName(), unitPrice, qty, subtotal));

            p.setQuantity(p.getQuantity() - qty); // dirty checking
        }

        // 5. Vaciar el carrito (el Cart en sí se conserva y queda reutilizable)
        cartItemRepository.deleteAll(items);

        return new OrderResponse(order.getId(), order.getCreatedAt(), order.getTotal(), itemResponses);
    }

    private Cart findCartByUser(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("Carrito no encontrado para el usuario " + userId));
    }

    private CartResponse buildCartResponse(Cart cart) {
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : items) {
            Product p = item.getProduct();
            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            String imageUrl = (p.getImagePath() == null || p.getImagePath().isBlank())
                    ? null
                    : "/uploads/" + p.getImagePath();

            itemResponses.add(new CartItemResponse(
                    item.getId(), p.getId(), p.getName(), p.getType(),
                    p.getPrice(), item.getQuantity(), subtotal, imageUrl));

            total = total.add(subtotal);
            totalItems += item.getQuantity();
        }

        return new CartResponse(cart.getId(), itemResponses, totalItems, total);
    }
}