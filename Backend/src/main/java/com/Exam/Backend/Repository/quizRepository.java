package com.Exam.Backend.Repository;

import com.Exam.Backend.Model.Exam.Category;
import com.Exam.Backend.Model.Exam.Quiz;
import com.Exam.Backend.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface quizRepository extends JpaRepository<Quiz,Long> {

    public List<Quiz> findBycategory(Category category);
    public boolean existsByCategory_Cid(Long cid);
    public List<Quiz> findByActive(Boolean active);
    public List<Quiz> findByCategoryAndActive(Category category,Boolean active);
    public List<Quiz> findByOwner(User owner);
}
