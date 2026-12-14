package com.Exam.Backend.Repository;

import com.Exam.Backend.Model.Exam.Category;
import com.Exam.Backend.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface categoryRepository extends JpaRepository<Category,Long> {
    java.util.List<Category> findByOwner(User owner);
}
