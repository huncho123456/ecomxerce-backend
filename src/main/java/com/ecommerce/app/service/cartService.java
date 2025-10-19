package com.ecommerce.app.service;

import com.ecommerce.app.entity.CartEntity;
import com.ecommerce.app.entity.CartItemEntity;
import com.ecommerce.app.entity.ProductEntity;
import com.ecommerce.app.repo.CartRepository;
import com.ecommerce.app.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class cartService {

    private final CartRepository cartRepo;
    private final ProductRepository productRepo;

    // 🛒 Add product to guest's cart
    public CartEntity addToCart(UUID guestId, Long productId, int qty) {
        ProductEntity product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Find existing cart or create new one
        CartEntity cart = cartRepo.findById(guestId)
                .orElseGet(() -> {
                    CartEntity newCart = new CartEntity();
                    newCart.setGuest_id(guestId);
                    return newCart;
                });

        // Check if the item already exists in the cart
        Optional<CartItemEntity> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // ✅ Increase quantity
            CartItemEntity item = existingItem.get();
            item.setQuantity(item.getQuantity() + qty);
        } else {
            // ✅ Add new item
            CartItemEntity newItem = new CartItemEntity();
            newItem.setProduct(product);
            newItem.setQuantity(qty);
            newItem.setCart(cart);
            cart.getItems().add(newItem);
        }

        cart.setUpdatedAt(Instant.now());
        return cartRepo.save(cart);
    }

    // 🧾 Get cart by guest ID
    public CartEntity getCart(UUID guestId) {
        return cartRepo.findById(guestId)
                .orElseGet(() -> {
                    CartEntity c = new CartEntity();
                    c.setGuest_id(guestId);
                    c.setUpdatedAt(Instant.now());
                    return cartRepo.save(c);
                });
    }

    public void clearCart(UUID guestId) {
        if (cartRepo.existsById(guestId)) {
            cartRepo.deleteById(guestId);
        }
    }
}
