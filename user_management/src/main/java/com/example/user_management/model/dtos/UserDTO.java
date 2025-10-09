package com.example.user_management.model.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    @NotNull(message = "id must not be null")
    private UUID id;

    @NotBlank(message = "Name must not be blank")
    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "Birthdate must not be null")
    @Past(message = "Birthday must be in the past")
    private LocalDate birthdate;
}
