package com.app.backend.dtos.internal;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class JobUserAccount {
    private String username;
    private String email;
    private Integer id;
}
