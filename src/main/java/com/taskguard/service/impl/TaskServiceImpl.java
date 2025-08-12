package com.taskguard.service.impl;

import com.taskguard.entity.Task;
import com.taskguard.entity.TaskStatus;
import com.taskguard.entity.User;
import com.taskguard.repository.TaskRepository;
import com.taskguard.repository.UserRepository;
import com.taskguard.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(Long id, Task taskDetails, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!isTaskAccessible(id, userId)) {
            throw new RuntimeException("Access denied: User does not have access to this task");
        }

        if (taskDetails.getTitle() != null) {
            task.setTitle(taskDetails.getTitle());
        }
        if (taskDetails.getDescription() != null) {
            task.setDescription(taskDetails.getDescription());
        }
        if (taskDetails.getStatus() != null) {
            task.setStatus(taskDetails.getStatus());
        }
        if (taskDetails.getPriority() != null) {
            task.setPriority(taskDetails.getPriority());
        }
        if (taskDetails.getDueDate() != null) {
            task.setDueDate(taskDetails.getDueDate());
        }
        if (taskDetails.getEstimatedHours() != null) {
            task.setEstimatedHours(taskDetails.getEstimatedHours());
        }
        if (taskDetails.getActualHours() != null) {
            task.setActualHours(taskDetails.getActualHours());
        }
        if (taskDetails.getAssignedTo() != null) {
            User assignedUser = userRepository.findById(taskDetails.getAssignedTo().getId())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found"));
            task.setAssignedTo(assignedUser);
        }

        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(Long id, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!isTaskAccessible(id, userId)) {
            throw new RuntimeException("Access denied: User does not have access to this task");
        }

        taskRepository.delete(task);
    }

    @Override
    public Task getTaskByIdAndUserAccess(Long id, Long userId) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!isTaskAccessible(id, userId)) {
            throw new RuntimeException("Access denied: User does not have access to this task");
        }

        return task;
    }

    @Override
    public List<Task> getTasksByUserAccess(Long userId) {
        return taskRepository.findByProjectAndUserAccess(null, userId);
    }

    @Override
    public List<Task> getTasksByProjectAndUserAccess(Long projectId, Long userId) {
        return taskRepository.findByProjectAndUserAccess(projectId, userId);
    }

    @Override
    public List<Task> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    @Override
    public List<Task> getTasksByAssignedUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return taskRepository.findByAssignedTo(user);
    }

    @Override
    public List<Task> getActiveTasksByUser(Long userId) {
        return taskRepository.findActiveTasksByUser(userId);
    }

    @Override
    public List<Task> getOverdueTasksByUser(Long userId) {
        List<Task> overdueTasks = taskRepository.findOverdueTasks(LocalDateTime.now());
        return overdueTasks.stream()
                .filter(task -> task.getAssignedTo() != null && task.getAssignedTo().getId().equals(userId))
                .toList();
    }

    @Override
    public List<Task> getTasksByStatus(String status) {
        try {
            TaskStatus taskStatus = TaskStatus.valueOf(status.toUpperCase());
            return taskRepository.findByStatus(taskStatus);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid task status: " + status);
        }
    }

    @Override
    public boolean isTaskAccessible(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Check if user is the task creator
        if (task.getCreatedBy().getId().equals(userId)) {
            return true;
        }

        // Check if user is assigned to the task
        if (task.getAssignedTo() != null && task.getAssignedTo().getId().equals(userId)) {
            return true;
        }

        // Check if user has access to the project
        if (task.getProject() != null) {
            return task.getProject().getOwner().getId().equals(userId) ||
                   task.getProject().getMembers().stream().anyMatch(member -> member.getId().equals(userId));
        }

        return false;
    }
}
