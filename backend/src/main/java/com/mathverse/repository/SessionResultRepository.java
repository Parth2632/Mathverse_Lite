package com.mathverse.repository;

import com.mathverse.entity.SessionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Database access for SessionResult rows.
 * Concepts: interfaces, Spring Data JPA derived queries.
 */
@Repository
public interface SessionResultRepository extends JpaRepository<SessionResult, Long> {

    // "findBy StudentId OrderBy Date Desc" becomes:
    // SELECT * FROM session_result WHERE student_id = ? ORDER BY date DESC
    List<SessionResult> findByStudentIdOrderByDateDesc(Long studentId);

    // "countBy StudentId" becomes: SELECT COUNT(*) FROM session_result WHERE student_id = ?
    long countByStudentId(Long studentId);
}
