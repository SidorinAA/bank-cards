package com.example.bankcards.entity.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.example.bankcards.entity.Roles;
import com.example.bankcards.entity.enums.Status;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserFilterModel {

    @NotNull(message= "Page must be set")
    @Builder.Default
    private PageModel page =  new PageModel(0, 10);

    private Long id;

    private String username;

    private String firstName;

    private String lastName;

    private String email;

    private String password;

    private Status status;

    private List<Long> cards;

    private List<Roles> roles;
}
