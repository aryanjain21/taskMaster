package com.taskmaster.controller;

import com.taskmaster.dto.request.TeamRequest;
import com.taskmaster.dto.response.ApiResponse;
import com.taskmaster.dto.response.TeamResponse;
import com.taskmaster.security.AuthUtil;
import com.taskmaster.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
@Tag(name = "Teams", description = "Team/project collaboration management")
public class TeamController {

    private final TeamService teamService;
    private final AuthUtil authUtil;

    @PostMapping
    @Operation(summary = "Create a new team/project")
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(
            @Valid @RequestBody TeamRequest request) {
        Long userId = authUtil.getCurrentUserId();
        TeamResponse response = teamService.createTeam(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Team created", response));
    }

    @GetMapping("/{teamId}")
    @Operation(summary = "Get team details")
    public ResponseEntity<ApiResponse<TeamResponse>> getTeam(@PathVariable Long teamId) {
        Long userId = authUtil.getCurrentUserId();
        TeamResponse response = teamService.getTeam(userId, teamId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PutMapping("/{teamId}")
    @Operation(summary = "Update team details")
    public ResponseEntity<ApiResponse<TeamResponse>> updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody TeamRequest request) {
        Long userId = authUtil.getCurrentUserId();
        TeamResponse response = teamService.updateTeam(userId, teamId, request);
        return ResponseEntity.ok(ApiResponse.success("Team updated", response));
    }

    @DeleteMapping("/{teamId}")
    @Operation(summary = "Delete a team (owner only)")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable Long teamId) {
        Long userId = authUtil.getCurrentUserId();
        teamService.deleteTeam(userId, teamId);
        return ResponseEntity.ok(ApiResponse.success("Team deleted"));
    }

    @GetMapping("/my")
    @Operation(summary = "Get all teams the current user belongs to")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getMyTeams() {
        Long userId = authUtil.getCurrentUserId();
        List<TeamResponse> response = teamService.getMyTeams(userId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/{teamId}/members")
    @Operation(summary = "Add a member to the team by username")
    public ResponseEntity<ApiResponse<TeamResponse>> addMember(
            @PathVariable Long teamId,
            @RequestParam String username) {
        Long userId = authUtil.getCurrentUserId();
        TeamResponse response = teamService.addMember(userId, teamId, username);
        return ResponseEntity.ok(ApiResponse.success("Member added", response));
    }

    @DeleteMapping("/{teamId}/members/{memberId}")
    @Operation(summary = "Remove a member from the team")
    public ResponseEntity<ApiResponse<TeamResponse>> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long memberId) {
        Long userId = authUtil.getCurrentUserId();
        TeamResponse response = teamService.removeMember(userId, teamId, memberId);
        return ResponseEntity.ok(ApiResponse.success("Member removed", response));
    }
}
