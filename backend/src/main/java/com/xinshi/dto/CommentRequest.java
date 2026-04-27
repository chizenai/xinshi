package com.xinshi.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private Long thoughtId;
}
