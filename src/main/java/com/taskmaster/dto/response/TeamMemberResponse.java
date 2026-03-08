package com.taskmaster.dto.response;

import com.taskmaster.enums.TeamRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberResponse {

    private Long id;
    private Long userId;
    private String username;
    private String fullName;
    private TeamRole role;
    private LocalDateTime joinedAt;
}
