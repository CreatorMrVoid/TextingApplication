package com.lenora.staj.websocket.persistence.repository;

import com.lenora.staj.websocket.persistence.model.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface TopicRepository extends JpaRepository<Topic, UUID> {

    @Query("""
            SELECT t FROM Topic t
            WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    Page<Topic> searchByNameOrDescription(@Param("query") String query, Pageable pageable);

    Page<Topic> findByCreatorUsername(String username, Pageable pageable);

    @Query("SELECT t FROM Topic t JOIN t.members m WHERE m.username = :username")
    Page<Topic> findLikedByUsername(@Param("username") String username, Pageable pageable);

    long countByCreatorUsername(String username);

    @Query("SELECT COUNT(t) FROM Topic t JOIN t.members m WHERE m.username = :username")
    long countLikedByUsername(@Param("username") String username);
}
