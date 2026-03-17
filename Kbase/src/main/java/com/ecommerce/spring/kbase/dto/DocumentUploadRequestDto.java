package com.ecommerce.spring.kbase.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUploadRequestDto {
    private Long projectId;
    private String title;
    private String description;
}
