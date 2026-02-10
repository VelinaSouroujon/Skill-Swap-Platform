package com.skillswap.application.service;

import com.skillswap.domain.model.Skill;
import com.skillswap.domain.model.User;
import com.skillswap.domain.repository.SkillRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    @Transactional
    public void createSkill(Skill skill, User teacher) {
        skill.setTeacher(teacher);
        skillRepository.save(skill);
    }

    @Transactional
    public void deleteSkill(Long skillId) {
        skillRepository.deleteById(skillId);
    }

    public List<Skill> searchSkills(String category, String sortBy, User currentUser) {
        Specification<Skill> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(category)) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (currentUser != null) {
                predicates.add(cb.notEqual(root.get("teacher"), currentUser));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        if ("rating".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "teacher.averageRating");
        } else if ("oldest".equals(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "createdAt");
        }

        return skillRepository.findAll(spec, sort);
    }

    public List<String> getAllCategories() {
        return skillRepository.findDistinctCategories();
    }

    public List<Skill> getSkillsByTeacher(User teacher) {
        return skillRepository.findByTeacher(teacher);
    }
}