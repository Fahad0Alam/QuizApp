package com.fd.quizApp.dao;

import com.fd.quizApp.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface Questiondao extends JpaRepository<Question,Integer> {

    List<Question> findByCategory(String category);

    @Query(value="SELECT * FROM Question q WHERE q.category=:category ORDER BY RANDOM() LIMIT :numQ", nativeQuery=true)

    List<Question> findRandomQuestionByCategory(String category, int numQ);
}
