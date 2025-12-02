package com.oriole.wp.model.dto.user;

import lombok.Data;

@Data
public class UserRegisterDto {
    private String username;
    private String password;
    private String studentName;

    private Integer groupID;

    private Boolean isTeamLeader;
    private String groupName;
    private String groupDescription;
}
