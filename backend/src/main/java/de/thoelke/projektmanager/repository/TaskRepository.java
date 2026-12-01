package de.thoelke.projektmanager.repository;

import de.thoelke.projektmanager.model.Task;
import de.thoelke.projektmanager.model.TaskStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectIdOrderByIdAsc(Long projectId);

    int countByProjectId(Long projectId);

    int countByProjectIdAndStatus(Long projectId, TaskStatus status);
}
