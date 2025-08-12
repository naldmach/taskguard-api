package com.taskguard.repository;

import com.taskguard.entity.Task;
import com.taskguard.entity.TaskStatus;
import com.taskguard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectId(Long projectId);
    
    List<Task> findByAssignedTo(User assignedTo);
    
    List<Task> findByStatus(TaskStatus status);
    
    List<Task> findByProjectIdAndStatus(Long projectId, TaskStatus status);
    
    @Query("SELECT t FROM Task t WHERE t.dueDate < :date AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("date") LocalDateTime date);
    
    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :userId AND t.status != 'COMPLETED'")
    List<Task> findActiveTasksByUser(@Param("userId") Long userId);
    
    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId AND (t.assignedTo.id = :userId OR t.createdBy.id = :userId)")
    List<Task> findByProjectAndUserAccess(@Param("projectId") Long projectId, @Param("userId") Long userId);
}
