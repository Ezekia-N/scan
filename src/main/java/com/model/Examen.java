package com.model;

import java.time.LocalDate;

public record Examen(int id, String matiere, LocalDate date, String session) {
}
