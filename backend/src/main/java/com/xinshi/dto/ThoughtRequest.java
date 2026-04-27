package com.xinshi.dto;

import lombok.Data;

@Data
public class ThoughtRequest {
    private String content;
    private String category;
    private Boolean isAnonymous = false;
}
