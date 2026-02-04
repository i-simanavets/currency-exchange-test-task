package com.gravityguild.currencyexchange.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Error response")
public class ErrorResponse {

    @Schema(description = "HTTP status code", example = "400")
    private Integer status;

    @Schema(description = "Error message", example = "Bad Request")
    private String error;

    @Schema(description = "Detailed error message", example = "Invalid request parameters")
    private String message;

    @Schema(description = "Request path", example = "/api/v1/currencies")
    private String path;

    @Schema(description = "Timestamp of the error", example = "2026-02-04T10:15:30")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
