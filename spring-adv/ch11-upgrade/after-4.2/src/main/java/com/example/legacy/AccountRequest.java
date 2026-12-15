package com.example.legacy;

import jakarta.validation.constraints.NotBlank;

public record AccountRequest(@NotBlank String owner) {
}
