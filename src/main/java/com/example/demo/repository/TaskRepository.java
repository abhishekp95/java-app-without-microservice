package com.example.demo.repository;

import com.example.demo.model.Task;
import com.example.demo.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
            SELECT t FROM Task t
            WHERE (LOWER(t.title) LIKE :pattern
                   OR LOWER(COALESCE(t.description, '')) LIKE :pattern)
            ORDER BY
              CASE t.status WHEN com.example.demo.model.TaskStatus.DONE THEN 1 ELSE 0 END ASC,
              t.dueDate ASC NULLS LAST,
              t.createdAt DESC
            """)
    List<Task> searchAll(@Param("pattern") String pattern);

    @Query("""
            SELECT t FROM Task t
            WHERE t.status = :status
              AND (LOWER(t.title) LIKE :pattern
                   OR LOWER(COALESCE(t.description, '')) LIKE :pattern)
            ORDER BY
              CASE t.status WHEN com.example.demo.model.TaskStatus.DONE THEN 1 ELSE 0 END ASC,
              t.dueDate ASC NULLS LAST,
              t.createdAt DESC
            """)
    List<Task> searchByStatus(@Param("status") TaskStatus status, @Param("pattern") String pattern);

    long countByStatus(TaskStatus status);
}
