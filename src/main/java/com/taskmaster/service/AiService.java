package com.taskmaster.service;

import com.taskmaster.dto.response.AiGenerateResponse;

public interface AiService {

    AiGenerateResponse generateTaskDescription(String input);
}
