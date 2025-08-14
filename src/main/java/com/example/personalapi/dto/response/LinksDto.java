package com.example.personalapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinksDto {
    private Long id;
    private String name;
    private String title;
    private String url;
    private String icon;
}
