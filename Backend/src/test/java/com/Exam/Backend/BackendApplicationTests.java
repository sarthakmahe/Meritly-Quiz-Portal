
package com.Exam.Backend;

import com.Exam.Backend.Model.questionPaper.QuestionPaper;
import com.Exam.Backend.Model.questionPaper.parentQuestion;
import com.Exam.Backend.Model.questionPaper.subQuestion;
import com.Exam.Backend.Repository.questionPaper.questionPaperRepository;
import com.Exam.Backend.Repository.questionPaper.subQuestionRepository;
import com.Exam.Backend.Service.questionPaper.parentQuestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    @Autowired
    private questionPaperRepository questionPaperRepository;

    @Autowired
    private parentQuestionService parentQuestionService;

    @Autowired
    private subQuestionRepository subQuestionRepository;

    @Test
    void contextLoads() {
    }

    @Test
    @Transactional
    void addQuestionPersistsSubQuestionsWithTheirParent() {
        QuestionPaper paper = questionPaperRepository.save(new QuestionPaper());
        parentQuestion question = new parentQuestion();
        question.setQuestionPaper(paper);
        question.setQuestionContent("Explain inheritance.");

        subQuestion subQuestion = new subQuestion();
        subQuestion.setQuestionContent("Give one example.");
        question.setSubQuestions(List.of(subQuestion));

        parentQuestion savedQuestion = parentQuestionService.addQuestion(question);

        assertEquals(1, subQuestionRepository.findByParentQuestion(savedQuestion).size());
    }
}
