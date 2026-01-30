package com.aichat.dto;

import lombok.Data;

@Data
public class CreateConversationRequest {
    private String userId = "default_user"; // MVP固定用户
    private String title;
}
