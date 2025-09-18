package com.wikicoding.spring_rabbit_demo.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ContentRequest {
    private final String content;
}
