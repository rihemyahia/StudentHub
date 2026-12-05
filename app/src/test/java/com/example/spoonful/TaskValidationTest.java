package com.example.spoonful;

import org.junit.Test;

import static org.junit.Assert.*;

public class TaskValidationTest {

    @Test
    public void testTaskCreation_SetsPropertiesCorrectly() {
        Task task = new Task(
                1,
                "Devoir de Mathématiques",
                "Résoudre les exercices 1 à 5",
                "2025-05-20",
                "Moyenne",
                "À faire",
                10,
                2
        );

        assertEquals(1, task.getId());
        assertEquals("Devoir de Mathématiques", task.getTitle());
        assertEquals("Résoudre les exercices 1 à 5", task.getDescription());
        assertEquals("2025-05-20", task.getDueDate());
        assertEquals("Moyenne", task.getPriority());
        assertEquals("À faire", task.getStatus());
        assertEquals(10, task.getSubjectId());
        assertEquals(2, task.getUserId());
    }

    @Test
    public void testTaskSetters_UpdatesValues() {
        Task task = new Task(1, "Old Title", "Old Desc", "2025-01-01", "Faible", "À faire", 1, 1);
        task.setTitle("New Title");
        task.setStatus("Terminée");
        task.setPriority("Élevée");

        assertEquals("New Title", task.getTitle());
        assertEquals("Terminée", task.getStatus());
        assertEquals("Élevée", task.getPriority());
    }
}
