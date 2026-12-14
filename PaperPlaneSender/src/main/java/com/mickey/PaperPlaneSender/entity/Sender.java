package com.mickey.PaperPlaneSender.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Sender {

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Enter a valid email address")
    private String to;

    @NotBlank(message = "Subject is required")
    @Size(max = 200, message = "Subject cannot exceed 200 characters")
    private String subject;

    @NotBlank(message = "Message is required")
    @Size(max = 10000, message = "Message is too long")
    private String message;
}
