package com.example.pcconfigurator.service;

import com.example.pcconfigurator.dto.*;
import com.example.pcconfigurator.entity.*;
import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.exception.EntityNotFoundException;
import com.example.pcconfigurator.form.BuildForm;
import com.example.pcconfigurator.form.BuildItemForm;
import com.example.pcconfigurator.form.CartCheckoutForm;
import com.example.pcconfigurator.repository.BuildRepository;
import com.example.pcconfigurator.repository.ComponentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class BuildService {

    private final BuildRepository buildRepository;
    private final ComponentRepository componentRepository;
    private final UserService userService;
    private final MetricsService metricsService;
    private final CompatibilityService compatibilityService;
    private final AuditLogService auditLogService;

    @Transactional
    public Build create(String email, BuildForm form) {
        User user = userService.findByEmail(email);
        Build build = createEmptyBuild(user, form.getName(), form.getDescription());

        Build saved = buildRepository.save(build);
        recalculateAndSave(saved);
        auditLogService.log(user, "CREATE_BUILD", "BUILD", saved.getId(), saved.getName());
        log.info("Build created id={} user={}", saved.getId(), user.getEmail());
        return saved;
    }

    @Transactional
    public Build createFromCart(String email, CartCheckoutForm form, Map<Long, Integer> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessValidationException("Корзина пуста, сборку создать нельзя");
        }
        User user = userService.findByEmail(email);
        Build build = buildRepository.save(createEmptyBuild(user, form.getName(), form.getDescription()));

        Map<ComponentCategoryName, Long> singleCategoryOccupancy = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entry : cartItems.entrySet()) {
            Component component = componentRepository.findById(entry.getKey())
                .orElseThrow(() -> new EntityNotFoundException("Компонент не найден: id=" + entry.getKey()));
            int qty = entry.getValue() == null ? 1 : entry.getValue();
            addOrMergeItem(build, component, qty, singleCategoryOccupancy);
            auditLogService.log(user, "ADD_ITEM", "BUILD", build.getId(),
                "componentId=" + component.getId() + ", qty=" + qty + " (from cart)");
        }

        build.setUpdatedAt(LocalDateTime.now());
        Build saved = recalculateAndSave(build);
        auditLogService.log(user, "CREATE_BUILD", "BUILD", saved.getId(), "Создана сборка из корзины");
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Build> findForUser(String email) {
        User user = userService.findByEmail(email);
        return buildRepository.findByUser_IdOrderByUpdatedAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public Build findAccessible(Long buildId, String email, boolean admin) {
        Build build = buildRepository.findById(buildId)
            .orElseThrow(() -> new EntityNotFoundException("Сборка не найдена: id=" + buildId));
        if (!admin && !build.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Нет доступа к этой сборке");
        }
        return build;
    }

    @Transactional(readOnly = true)
    public Build findById(Long buildId) {
        return buildRepository.findById(buildId)
            .orElseThrow(() -> new EntityNotFoundException("Сборка не найдена: id=" + buildId));
    }

    @Transactional(readOnly = true)
    public List<Build> findAccessibleByIds(List<Long> ids, String email, boolean admin) {
        List<Build> builds = buildRepository.findByIdIn(ids);
        if (builds.size() != ids.size()) {
            throw new EntityNotFoundException("Некоторые сборки не найдены");
        }
        if (admin) {
            return builds;
        }
        List<Build> accessible = builds.stream()
            .filter(build -> build.getUser().getEmail().equalsIgnoreCase(email))
            .toList();
        if (accessible.size() != ids.size()) {
            throw new AccessDeniedException("Одна или несколько сборок недоступны");
        }
        return accessible;
    }

    @Transactional(readOnly = true)
    public List<Build> findByIdsPublic(List<Long> ids) {
        List<Build> builds = buildRepository.findByIdIn(ids);
        if (builds.size() != ids.size()) {
            throw new EntityNotFoundException("Некоторые сборки не найдены");
        }
        return builds;
    }

    @Transactional
    public Build addItem(Long buildId, BuildItemForm form, String email, boolean admin) {
        Build build = findAccessible(buildId, email, admin);
        if (form.getQty() == null || form.getQty() < 1) {
            throw new BusinessValidationException("Количество должно быть не меньше 1");
        }

        Component component = componentRepository.findById(form.getComponentId())
            .orElseThrow(() -> new EntityNotFoundException("Компонент не найден: id=" + form.getComponentId()));

        addOrMergeItem(build, component, form.getQty(), null);

        build.setUpdatedAt(LocalDateTime.now());
        Build saved = recalculateAndSave(build);
        auditLogService.logByEmail(email, "ADD_ITEM", "BUILD", buildId,
            "componentId=" + component.getId() + ", qty=" + form.getQty());
        return saved;
    }

    @Transactional
    public Build updateQty(Long buildId, Long itemId, Integer qty, String email, boolean admin) {
        Build build = findAccessible(buildId, email, admin);
        if (qty == null || qty < 1) {
            throw new BusinessValidationException("Количество должно быть не меньше 1");
        }
        BuildItem item = build.getItems().stream()
            .filter(i -> Objects.equals(i.getId(), itemId))
            .findFirst()
            .orElseThrow(() -> new EntityNotFoundException("Элемент сборки не найден: id=" + itemId));
        item.setQty(qty);
        build.setUpdatedAt(LocalDateTime.now());

        Build saved = recalculateAndSave(build);
        auditLogService.logByEmail(email, "UPDATE_QTY", "BUILD_ITEM", itemId, "qty=" + qty);
        return saved;
    }

    @Transactional
    public Build removeItem(Long buildId, Long itemId, String email, boolean admin) {
        Build build = findAccessible(buildId, email, admin);
        boolean removed = build.getItems().removeIf(item -> Objects.equals(item.getId(), itemId));
        if (!removed) {
            throw new EntityNotFoundException("Элемент сборки не найден: id=" + itemId);
        }
        build.setUpdatedAt(LocalDateTime.now());
        Build saved = recalculateAndSave(build);
        auditLogService.logByEmail(email, "REMOVE_ITEM", "BUILD_ITEM", itemId, "Removed from build=" + buildId);
        return saved;
    }

    @Transactional
    public void recalculateAllBuilds() {
        List<Build> builds = buildRepository.findAll();
        builds.forEach(this::recalculateAndSave);
        log.info("Recalculated metrics for {} builds", builds.size());
    }

    @Transactional(readOnly = true)
    public CompatibilityResultDto evaluateCompatibility(Build build) {
        return compatibilityService.evaluate(build);
    }

    @Transactional(readOnly = true)
    public BuildDetailsApiDto apiView(Long buildId) {
        Build build = findById(buildId);
        return BuildDetailsApiDto.builder()
            .id(build.getId())
            .name(build.getName())
            .description(build.getDescription())
            .items(build.getItems().stream().map(item -> BuildItemDto.builder()
                .itemId(item.getId())
                .category(item.getCategory().getName())
                .componentId(item.getComponent().getId())
                .componentName(item.getComponent().getVendor() + " " + item.getComponent().getModel())
                .qty(item.getQty())
                .build()).toList())
            .metrics(toMetricsDto(build.getMetrics()))
            .compatibility(compatibilityService.evaluate(build))
            .build();
    }

    @Transactional(readOnly = true)
    public BuildVisualDto visualView(Long buildId) {
        Build build = findById(buildId);
        CompatibilityResultDto compatibility = compatibilityService.evaluate(build);
        return BuildVisualDto.builder()
            .buildId(build.getId())
            .buildName(build.getName())
            .compatible(compatibility.isCompatible())
            .issues(compatibility.getIssues())
            .components(build.getItems().stream()
                .map(item -> VisualComponentDto.builder()
                    .componentId(item.getComponent().getId())
                    .category(item.getCategory().getName())
                    .vendor(item.getComponent().getVendor())
                    .model(item.getComponent().getModel())
                    .qty(item.getQty())
                    .imageUrl(item.getComponent().getImageUrl())
                    .specs(item.getComponent().getSpecs().stream()
                        .collect(java.util.stream.Collectors.toMap(
                            ComponentSpec::getSpecKey,
                            ComponentSpec::getSpecValue,
                            (a, b) -> a,
                            java.util.LinkedHashMap::new)))
                    .build())
                .toList())
            .build();
    }

    private Build recalculateAndSave(Build build) {
        BuildMetricsDto calculated = metricsService.calculate(build);
        BuildMetric metric = build.getMetrics();
        if (metric == null) {
            metric = new BuildMetric();
            metric.setBuild(build);
            build.setMetrics(metric);
        }
        metric.setTotalPrice(calculated.getTotalPrice());
        metric.setTotalPower(calculated.getTotalPower());
        metric.setPerformanceScore(calculated.getPerformanceScore());
        metric.setPerfPerPrice(calculated.getPerfPerPrice());
        return buildRepository.save(build);
    }

    private Build createEmptyBuild(User user, String name, String description) {
        Build build = new Build();
        String normalizedName = name == null ? "" : name.trim();
        build.setUser(user);
        build.setName(normalizedName.isBlank() ? "Новая сборка" : normalizedName);
        build.setDescription(description);
        build.setCreatedAt(LocalDateTime.now());
        build.setUpdatedAt(LocalDateTime.now());
        return build;
    }

    private void addOrMergeItem(
        Build build,
        Component component,
        Integer qty,
        Map<ComponentCategoryName, Long> singleCategoryOccupancy
    ) {
        int safeQty = qty == null ? 1 : qty;
        if (safeQty < 1) {
            throw new BusinessValidationException("Количество должно быть не меньше 1");
        }

        ComponentCategoryName category = component.getCategory().getName();
        List<BuildItem> sameCategory = build.getItems().stream()
            .filter(item -> item.getCategory().getName() == category)
            .toList();

        if (category.isSingleSelect() && !sameCategory.isEmpty()) {
            BuildItem existing = sameCategory.get(0);
            if (!Objects.equals(existing.getComponent().getId(), component.getId())) {
                throw new BusinessValidationException("Категория " + category + " допускает только один компонент");
            }
        }

        if (singleCategoryOccupancy != null && category.isSingleSelect()) {
            Long existed = singleCategoryOccupancy.get(category);
            if (existed != null && !Objects.equals(existed, component.getId())) {
                throw new BusinessValidationException(
                    "В корзине несколько разных компонентов категории " + category + ". Оставьте только один.");
            }
            singleCategoryOccupancy.put(category, component.getId());
        }

        BuildItem existing = build.getItems().stream()
            .filter(item -> Objects.equals(item.getComponent().getId(), component.getId()))
            .findFirst()
            .orElse(null);

        if (existing != null) {
            existing.setQty(existing.getQty() + safeQty);
            return;
        }

        BuildItem item = new BuildItem();
        item.setBuild(build);
        item.setCategory(component.getCategory());
        item.setComponent(component);
        item.setQty(safeQty);
        build.getItems().add(item);
    }

    private BuildMetricsDto toMetricsDto(BuildMetric metric) {
        if (metric == null) {
            return BuildMetricsDto.builder().build();
        }
        return BuildMetricsDto.builder()
            .totalPrice(metric.getTotalPrice())
            .totalPower(metric.getTotalPower())
            .performanceScore(metric.getPerformanceScore())
            .perfPerPrice(metric.getPerfPerPrice())
            .build();
    }
}
