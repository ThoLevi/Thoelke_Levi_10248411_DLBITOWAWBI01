package de.thoelke.projektmanager.dto;

import de.thoelke.projektmanager.model.Role;
import de.thoelke.projektmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Alle Ein-/Ausgabeobjekte der REST-API an einer Stelle. */
public final class Dtos {

    private Dtos() {
    }

    public record UserResponse(Long id, String username, Role role) {
    }

    public record UserRequest(@NotBlank String username,
                              @NotBlank @Size(min = 4) String password,
                              @NotNull Role role) {
    }

    public record RoleRequest(@NotNull Role role) {
    }

    public record ProjectRequest(@NotBlank String name, String description) {
    }

    public record MembersRequest(@NotNull List<Long> userIds) {
    }

    public record ProjectResponse(Long id, String name, String description, boolean archived,
                                  List<UserResponse> members,
                                  int totalTasks, int doneTasks, int progressPercent,
                                  boolean canManage) {
    }

    public record TaskRequest(@NotBlank String title, String description, @NotNull TaskStatus status) {
    }

    public record TaskResponse(Long id, String title, String description, TaskStatus status, Long projectId) {
    }
}
