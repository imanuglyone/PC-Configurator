package com.example.pcconfigurator.service;

import com.example.pcconfigurator.entity.Component;
import com.example.pcconfigurator.entity.PriceHistory;
import com.example.pcconfigurator.repository.PriceHistoryRepository;
import com.example.pcconfigurator.util.MoneyFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceHistoryService {

    private final PriceHistoryRepository priceHistoryRepository;
    private final MoneyFormatter money;

    @Transactional
    public void capture(Component component) {
        PriceHistory history = new PriceHistory();
        history.setComponent(component);
        history.setPrice(component.getPrice());
        history.setCapturedAt(LocalDateTime.now());
        priceHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<PriceHistory> getHistory(Long componentId) {
        return priceHistoryRepository.findByComponent_IdOrderByCapturedAtDesc(componentId);
    }

    @Transactional(readOnly = true)
    public String describeChange(Long componentId) {
        List<PriceHistory> history = getHistory(componentId);
        if (history.size() < 2) {
            return "Недостаточно данных для анализа динамики цены";
        }

        BigDecimal last = history.get(0).getPrice();
        BigDecimal previous = history.get(1).getPrice();
        BigDecimal diff = last.subtract(previous);
        int sign = diff.signum();
        if (sign > 0) {
            return "Цена выросла на " + money.rub(diff);
        }
        if (sign < 0) {
            return "Цена снизилась на " + money.rub(diff.abs());
        }
        return "Цена не изменилась относительно предыдущего значения";
    }

    @Transactional(readOnly = true)
    public String describeChange30Days(Long componentId) {
        List<PriceHistory> history = getHistory(componentId);
        if (history.isEmpty()) {
            return "История цен отсутствует";
        }
        BigDecimal current = history.get(0).getPrice();
        LocalDateTime border = LocalDateTime.now().minusDays(30);
        PriceHistory old = history.stream()
            .filter(h -> h.getCapturedAt().isBefore(border))
            .findFirst()
            .orElse(null);
        if (old == null) {
            return describeChange(componentId);
        }
        BigDecimal diff = current.subtract(old.getPrice());
        if (diff.signum() > 0) {
            return "Изменение за 30 дней: +" + money.rubNoSuffix(diff) + " ₽";
        }
        if (diff.signum() < 0) {
            return "Изменение за 30 дней: -" + money.rubNoSuffix(diff.abs()) + " ₽";
        }
        return "Изменение за 30 дней: 0";
    }
}
