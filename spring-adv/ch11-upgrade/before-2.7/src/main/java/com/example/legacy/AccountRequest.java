package com.example.legacy;

import javax.validation.constraints.NotBlank;

public record AccountRequest(@NotBlank String owner) {
}
