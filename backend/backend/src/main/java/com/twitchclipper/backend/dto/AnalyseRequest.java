package com.twitchclipper.backend.dto;

import lombok.Data;

import java.util.List;

public class AnalyseRequest {
    private String vodUrl;
    private Integer sensitivity;
    private List<String> keywords;
}
