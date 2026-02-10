package com.skillswap.domain.repository;

import com.skillswap.domain.model.Skill;
import com.skillswap.domain.model.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long>, JpaSpecificationExecutor<Skill> {
    List<Skill> findByTitleContainingIgnoreCase(String keyword);

    List<Skill> findByTeacher(User teacher);

    List<Skill> findByCategory(String category);

    @Query("SELECT DISTINCT s.category FROM Skill s")
    List<String> findDistinctCategories();
}