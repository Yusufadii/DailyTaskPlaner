package com.example.tugas1;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TaskManagerTest {

    private TaskManager manager;

    @Before
    public void setUp() {
        manager = new TaskManager();
    }

    @Test
    public void titleValidation_rejectsEmptyAndAcceptsText() {
        assertFalse(manager.isValidTitle(""));
        assertFalse(manager.isValidTitle("   "));
        assertTrue(manager.isValidTitle("Kerjakan Tugas 1"));
    }

    @Test
    public void normalizeUrl_addsHttpsWhenMissing() {
        assertEquals("https://example.com", manager.normalizeUrl("example.com"));
        assertEquals("https://developer.android.com", manager.normalizeUrl("https://developer.android.com"));
        assertEquals("", manager.normalizeUrl("   "));
    }

    @Test
    public void addAndRemoveTask_updatesListSize() {
        Task t1 = new Task("Belajar", "Bab 5", "", "Kuliah", "Tinggi",
                "2026-12-07", "10:00", true);
        manager.addTask(t1);
        assertEquals(1, manager.getTasks().size());
        assertEquals(3, manager.getPriorityScore("Tinggi"));

        manager.removeTaskAt(0);
        assertEquals(0, manager.getTasks().size());
    }

    @Test
    public void newTask_defaultsToNotStarted_andStatusIsChangeable() {
        Task t1 = new Task("Belajar", "Bab 5", "", "Kuliah", "Tinggi",
                "2026-12-07", "10:00", true);
        assertEquals(Task.Status.NOT_STARTED, t1.getStatus());

        t1.setStatus(Task.Status.IN_PROGRESS);
        assertEquals(Task.Status.IN_PROGRESS, t1.getStatus());

        t1.setStatus(Task.Status.DONE);
        assertEquals(Task.Status.DONE, t1.getStatus());
    }
}
