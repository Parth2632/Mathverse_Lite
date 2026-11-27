package com.mathverse.repository;

import com.mathverse.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Database access for User rows. We only write the interface; Spring writes the code.
 * Concepts: interfaces, Spring Data JPA (query generated from the method name).
 * JpaRepository<User, Long> already gives save(), findById(), findAll(), count(), delete()...
 */
// @Repository = marks this as a data-access component (Spring creates the implementation).
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring reads the name "findBy" + "Username" and runs:
    // SELECT * FROM app_users WHERE username = ?   (returns null if nothing is found)
    User findByUsername(String username);
}
