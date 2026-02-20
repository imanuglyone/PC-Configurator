package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.CartItemViewDto;
import com.example.pcconfigurator.entity.Component;
import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.exception.EntityNotFoundException;
import com.example.pcconfigurator.repository.ComponentRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    public static final String SESSION_KEY = "pc_cart";

    private final ComponentRepository componentRepository;

    public void addItem(HttpSession session, Long componentId, int qty) {
        if (qty < 1) {
            throw new BusinessValidationException("Количество должно быть не меньше 1");
        }
        if (!componentRepository.existsById(componentId)) {
            throw new EntityNotFoundException("Компонент не найден");
        }
        Map<Long, Integer> cart = cartMap(session);
        cart.merge(componentId, qty, Integer::sum);
    }

    public void updateQty(HttpSession session, Long componentId, int qty) {
        if (qty < 1) {
            throw new BusinessValidationException("Количество должно быть не меньше 1");
        }
        Map<Long, Integer> cart = cartMap(session);
        if (!cart.containsKey(componentId)) {
            throw new EntityNotFoundException("Товар не найден в корзине");
        }
        cart.put(componentId, qty);
    }

    public void removeItem(HttpSession session, Long componentId) {
        cartMap(session).remove(componentId);
    }

    public void clear(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
    }

    public boolean isEmpty(HttpSession session) {
        return cartMap(session).isEmpty();
    }

    public int totalCount(HttpSession session) {
        return cartMap(session).values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<Long, Integer> snapshot(HttpSession session) {
        return new LinkedHashMap<>(cartMap(session));
    }

    @Transactional(readOnly = true)
    public List<CartItemViewDto> viewItems(HttpSession session) {
        Map<Long, Integer> cart = cartMap(session);
        if (cart.isEmpty()) {
            return List.of();
        }
        List<Long> ids = cart.keySet().stream().toList();
        List<Component> components = componentRepository.findAllById(ids);
        Map<Long, Component> byId = components.stream().collect(Collectors.toMap(Component::getId, c -> c));

        return ids.stream()
            .filter(byId::containsKey)
            .map(id -> {
                Component component = byId.get(id);
                int qty = cart.get(id);
                BigDecimal line = component.getPrice().multiply(BigDecimal.valueOf(qty));
                return CartItemViewDto.builder()
                    .componentId(component.getId())
                    .componentName(component.getVendor() + " " + component.getModel())
                    .category(component.getCategory().getName())
                    .unitPrice(component.getPrice())
                    .qty(qty)
                    .lineTotal(line)
                    .build();
            })
            .toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal totalPrice(HttpSession session) {
        return viewItems(session).stream()
            .map(CartItemViewDto::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> cartMap(HttpSession session) {
        Object value = session.getAttribute(SESSION_KEY);
        if (value instanceof Map<?, ?> map) {
            return (Map<Long, Integer>) map;
        }
        Map<Long, Integer> cart = new LinkedHashMap<>();
        session.setAttribute(SESSION_KEY, cart);
        return cart;
    }
}
