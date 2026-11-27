package com.mathverse.repository;

import com.mathverse.entity.TopicMastery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database access for TopicMastery rows.
 * Concepts: interfaces, Spring Data JPA derived queries with two conditions.
 */
@Repository
public interface TopicMasteryRepository extends JpaRepository<TopicMastery, Long> {

    // SELECT * FROM topic_mastery WHERE student_id = ? AND topic = ?   (null if not found)
    TopicMastery findByStudentIdAndTopic(Long studentId, String topic);
}
