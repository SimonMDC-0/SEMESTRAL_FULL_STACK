package com.thy.backend.repository;

import com.thy.backend.model.ArticuloBlog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticuloBlogRepository extends JpaRepository<ArticuloBlog, Long> {
}
