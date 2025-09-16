package com.codewithmosh.store.dtos;

import lombok.Data;

@Data
public class ChangePassWordDTO {
    private String oldPassword;
    private String newPassword;
}
