package com.example.pcconfigurator.service;

import com.example.pcconfigurator.entity.CompatibilityRule;
import com.example.pcconfigurator.form.CompatibilityRuleForm;
import com.example.pcconfigurator.repository.CompatibilityRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompatibilityRuleService {

    private final CompatibilityRuleRepository ruleRepository;

    @Transactional(readOnly = true)
    public List<CompatibilityRule> list() {
        return ruleRepository.findAll().stream()
            .sorted(Comparator.comparing(CompatibilityRule::getId))
            .toList();
    }

    @Transactional
    public CompatibilityRule create(CompatibilityRuleForm form) {
        CompatibilityRule rule = new CompatibilityRule();
        rule.setRuleType(form.getRuleType().trim());
        rule.setLeftKey(form.getLeftKey().trim());
        rule.setLeftValue(form.getLeftValue().trim());
        rule.setRightKey(form.getRightKey().trim());
        rule.setRightValue(form.getRightValue().trim());
        rule.setMessage(form.getMessage().trim());
        rule.setSeverity(form.getSeverity());
        return ruleRepository.save(rule);
    }
}
