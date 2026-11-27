package com.mathverse.repository;

import com.mathverse.entity.QuestionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Database access for QuestionResult rows.
 * Concept: derived query - "findBy SessionId OrderBy QuestionNumber" =
 * SELECT * FROM question_result WHERE session_id = ? ORDER BY question_number
 */
@Repository
public interface QuestionResultRepository extends JpaRepository<QuestionResult, Long> {

    List<QuestionResult> findBySessionIdOrderByQuestionNumber(Long sessionId);
}
