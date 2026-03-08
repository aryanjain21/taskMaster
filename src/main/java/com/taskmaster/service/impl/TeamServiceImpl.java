package com.taskmaster.service.impl;

import com.taskmaster.dto.request.TeamRequest;
import com.taskmaster.dto.response.TeamMemberResponse;
import com.taskmaster.dto.response.TeamResponse;
import com.taskmaster.entity.Team;
import com.taskmaster.entity.TeamMember;
import com.taskmaster.entity.User;
import com.taskmaster.enums.NotificationType;
import com.taskmaster.enums.TeamRole;
import com.taskmaster.exception.BadRequestException;
import com.taskmaster.exception.ResourceNotFoundException;
import com.taskmaster.exception.UnauthorizedException;
import com.taskmaster.repository.TeamMemberRepository;
import com.taskmaster.repository.TeamRepository;
import com.taskmaster.repository.UserRepository;
import com.taskmaster.service.NotificationService;
import com.taskmaster.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public TeamResponse createTeam(Long userId, TeamRequest request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        team = teamRepository.save(team);

        TeamMember ownerMember = TeamMember.builder()
                .team(team)
                .user(owner)
                .role(TeamRole.OWNER)
                .build();
        teamMemberRepository.save(ownerMember);

        return mapToTeamResponse(team);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getTeam(Long userId, Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new UnauthorizedException("You are not a member of this team");
        }

        return mapToTeamResponse(team);
    }

    @Override
    @Transactional
    public TeamResponse updateTeam(Long userId, Long teamId, TeamRequest request) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        validateTeamAdmin(teamId, userId);

        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team = teamRepository.save(team);

        return mapToTeamResponse(team);
    }

    @Override
    @Transactional
    public void deleteTeam(Long userId, Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        if (!team.getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("Only the team owner can delete the team");
        }

        teamRepository.delete(team);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponse> getMyTeams(Long userId) {
        return teamRepository.findTeamsByUserId(userId).stream()
                .map(this::mapToTeamResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TeamResponse addMember(Long userId, Long teamId, String username) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        validateTeamAdmin(teamId, userId);

        User newMember = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        if (teamMemberRepository.existsByTeamIdAndUserId(teamId, newMember.getId())) {
            throw new BadRequestException("User is already a team member");
        }

        TeamMember member = TeamMember.builder()
                .team(team)
                .user(newMember)
                .role(TeamRole.MEMBER)
                .build();
        teamMemberRepository.save(member);

        notificationService.sendNotification(
                newMember,
                "You have been added to team: " + team.getName(),
                NotificationType.TEAM_INVITATION,
                null
        );

        return mapToTeamResponse(team);
    }

    @Override
    @Transactional
    public TeamResponse removeMember(Long userId, Long teamId, Long memberId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));

        validateTeamAdmin(teamId, userId);

        if (team.getOwner().getId().equals(memberId)) {
            throw new BadRequestException("Cannot remove the team owner");
        }

        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Team member not found"));

        teamMemberRepository.delete(member);
        return mapToTeamResponse(team);
    }

    private void validateTeamAdmin(Long teamId, Long userId) {
        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId)
                .orElseThrow(() -> new UnauthorizedException("You are not a member of this team"));

        if (member.getRole() != TeamRole.OWNER && member.getRole() != TeamRole.ADMIN) {
            throw new UnauthorizedException("You don't have admin privileges in this team");
        }
    }

    private TeamResponse mapToTeamResponse(Team team) {
        List<TeamMemberResponse> memberResponses = teamMemberRepository.findByTeamId(team.getId())
                .stream()
                .map(m -> TeamMemberResponse.builder()
                        .id(m.getId())
                        .userId(m.getUser().getId())
                        .username(m.getUser().getUsername())
                        .fullName(m.getUser().getFullName())
                        .role(m.getRole())
                        .joinedAt(m.getJoinedAt())
                        .build())
                .collect(Collectors.toList());

        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .owner(AuthServiceImpl.mapToUserResponse(team.getOwner()))
                .members(memberResponses)
                .createdAt(team.getCreatedAt())
                .build();
    }
}
