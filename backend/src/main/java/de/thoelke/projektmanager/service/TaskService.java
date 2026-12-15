package de.thoelke.projektmanager.service;

import de.thoelke.projektmanager.dto.Dtos.TaskRequest;
import de.thoelke.projektmanager.dto.Dtos.TaskResponse;
import de.thoelke.projektmanager.model.Project;
import de.thoelke.projektmanager.model.Task;
import de.thoelke.projektmanager.repository.TaskRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class TaskService {

    private final TaskRepository tasks;
    private final ProjectService projectService;
    private final UserService userService;

    public TaskService(TaskRepository tasks, ProjectService projectService, UserService userService) {
        this.tasks = tasks;
        this.projectService = projectService;
        this.userService = userService;
    }

    public List<TaskResponse> list(Long projectId) {
        projectService.findVisible(projectId, userService.current());
        return tasks.findByProjectIdOrderByIdAsc(projectId).stream().map(TaskService::toResponse).toList();
    }

    public TaskResponse create(Long projectId, TaskRequest req) {
        Project project = projectService.findVisible(projectId, userService.current());
        return toResponse(tasks.save(new Task(req.title(), req.description(), req.status(), project)));
    }

    /** Bearbeiten inkl. Statuswechsel (offen / in Bearbeitung / erledigt). */
    public TaskResponse update(Long taskId, TaskRequest req) {
        Task task = tasks.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        projectService.findVisible(task.getProject().getId(), userService.current());
        task.setTitle(req.title());
        task.setDescription(req.description());
        task.setStatus(req.status());
        return toResponse(task);
    }

    private static TaskResponse toResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getProject().getId());
    }
}
