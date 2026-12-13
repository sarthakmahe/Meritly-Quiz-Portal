package com.Exam.Backend.Controller;

import com.Exam.Backend.Model.Exam.Question;
import com.Exam.Backend.Model.Exam.Quiz;
import com.Exam.Backend.Service.questionService;
import com.Exam.Backend.Service.quizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/question")
@CrossOrigin(origins = "http://localhost:4200")
public class questionController {

    @Autowired
    private questionService questionService;

    @Autowired
    private quizService quizService;

    @PostMapping("/")
    public Question addQuestion(@RequestBody Question question){
        return this.questionService.addQuestion(question);
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllQuestions(){
        return ResponseEntity.ok(this.questionService.getAllQuestions());
    }

    @GetMapping("/{id}")
    public Question getQuestionById(@PathVariable Long id){
        return this.questionService.getQuestionById(id);
    }

    @PutMapping("/{id}")
    public Question updateQuestion(@PathVariable Long id,@RequestBody Question question) throws Exception {
        return this.questionService.updateQuestion(id,question);
    }

    @DeleteMapping("/{qid}")
    public void deleteQuestion(@PathVariable Long qid){
        this.questionService.deleteQuestion(qid);
    }

    @GetMapping("/quiz/{qId}")
    public ResponseEntity<List<Question>> getAllQuestionsOfQuiz(@PathVariable Long qId) {
        try {
            Quiz quiz = this.quizService.getQuizById(qId);
            List<Question> questions = quiz.getQuestions();

            if (questions.size() > Integer.parseInt(quiz.getNumberOfQuestions())) {
                questions = questions.subList(0, Integer.parseInt(quiz.getNumberOfQuestions()));
            }

            Collections.shuffle(questions);
            return ResponseEntity.ok(questions);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/quiz/all/{qId}")
    public ResponseEntity<List<Question>> getAllQuestionsOfQuizAdmin(@PathVariable Long qId) {
       Quiz quiz=new Quiz();
       quiz.setQid(qId);
       List<Question> questions=this.questionService.getQuestionsOfQuiz(quiz);
       return  ResponseEntity.ok(questions);
    }

    @PostMapping("/eval-quiz")
    public ResponseEntity<?> evalQuiz(@RequestBody List<Question> questions){
        int marksGot=0;
        double correctAnswers=0;
        int attempts=0;
        List<Map<String, Object>> review = new ArrayList<>();

        for(Question submittedQuestion:questions){
            Question question=this.questionService.get(submittedQuestion.getQid());
            String selectedAnswer = submittedQuestion.getGivenAnswer();
            boolean isCorrect = question.getAnswer() != null
                    && question.getAnswer().trim().equals(selectedAnswer);

            if(isCorrect){
                    correctAnswers++;
                    double marksForSingle=Double.parseDouble(questions.get(0).getQuiz().getMaxMarks())/questions.size();
                    marksGot+= (int) marksForSingle;
            }
            if(selectedAnswer != null && !selectedAnswer.isBlank()){
                    attempts++;
            }

            Map<String, Object> reviewQuestion = new LinkedHashMap<>();
            reviewQuestion.put("qid", question.getQid());
            reviewQuestion.put("content", question.getContent());
            reviewQuestion.put("selectedAnswer", selectedAnswer);
            reviewQuestion.put("correctAnswer", question.getAnswer());
            reviewQuestion.put("isCorrect", isCorrect);
            review.add(reviewQuestion);

        }
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("marksGot", marksGot);
        map.put("correctAnswers", correctAnswers);
        map.put("attempts", attempts);
        map.put("review", review);
        return ResponseEntity.ok(map);
    }





}
