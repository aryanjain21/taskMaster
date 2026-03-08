package com.taskmaster.service;

import com.taskmaster.dto.request.TeamRequest;
import com.taskmaster.dto.response.TeamResponse;

import java.util.List;

public interface TeamService {

    TeamResponse createTeam(Long userId, TeamRequest request);

    TeamResponse getTeam(Long userId, Long teamId);

    TeamResponse updateTeam(Long userId, Long teamId, TeamRequest request);

    void deleteTeam(Long userId, Long teamId);

    List<TeamResponse> getMyTeams(Long userId);

    TeamResponse addMember(Long userId, Long teamId, String username);

    TeamResponse removeMember(Long userId, Long teamId, Long memberId);
}
