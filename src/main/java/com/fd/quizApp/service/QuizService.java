package com.fd.quizApp.service;

import com.fd.quizApp.dao.Questiondao;
import com.fd.quizApp.dao.QuizDao;
import com.fd.quizApp.model.Question;
import com.fd.quizApp.model.QuestionWrapper;
import com.fd.quizApp.model.Quiz;
import com.fd.quizApp.model.Responses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class QuizService {

    @Autowired
    QuizDao quizDao;
    @Autowired
    Questiondao questionDao;

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

        List<Question> question = questionDao.findRandomQuestionByCategory(category,numQ);

        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestion(question);
        quizDao.save(quiz);

        return new ResponseEntity<>("Success", HttpStatus.CREATED);

    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestion(Integer id) {

        Optional <Quiz> quiz = quizDao.findById(id);
        List<Question> getQuestionFromDB = quiz.get().getQuestion();
        List<QuestionWrapper> questionForUser = new ArrayList<>();

        for(Question q : getQuestionFromDB){
            QuestionWrapper qw = new QuestionWrapper(q.getId(),q.getQuestion_title(),q.getOption1(),q.getOption2(), q.getOption3(), q.getOption4());
            questionForUser.add(qw);
        }

        return new ResponseEntity<>(questionForUser,HttpStatus.OK);
    }

    public ResponseEntity<Integer> calculateResult(Integer Id, List<Responses> responses) {
        Quiz quiz = quizDao.findById(Id).get();
        List<Question> questions = quiz.getQuestion();
        Map<Integer, String> correctAnswerMap = questions.stream()
                .collect(Collectors.toMap(Question::getId, Question::getRightAnswer));

        int right = 0;

        for (Responses response : responses) {
            String correctAnswer = correctAnswerMap.get(response.getId()); // Match by id
            String userAnswer = response.getResponse();

            if (correctAnswer != null && userAnswer != null
                    && userAnswer.trim().equalsIgnoreCase(correctAnswer.trim())) {
                right++;
            }
        }
        return new ResponseEntity<>(right,HttpStatus.OK);
    }
}
