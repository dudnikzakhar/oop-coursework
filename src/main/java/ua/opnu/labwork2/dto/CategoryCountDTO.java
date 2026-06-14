package ua.opnu.labwork2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CategoryCountDTO {
    private String categoryName;
    private Long eventCount;
}