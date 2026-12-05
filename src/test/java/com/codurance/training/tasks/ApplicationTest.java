package com.codurance.training.tasks;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

/**
 * Pruebas de sistema: escribimos comandos como lo haría el usuario
 * y comprobamos lo que se imprime por pantalla.
 */
public final class ApplicationTest {
    // Reloj parado en el 4 de diciembre de 2026 para que los tests no dependan del día real
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneId.of("UTC"));

    /** Ejecuta los comandos (añade "quit" al final) y devuelve lo que se ha impreso. */
    private String run(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());

        StringWriter output = new StringWriter();
        new TaskList(new BufferedReader(new StringReader(input.toString())), new PrintWriter(output), CLOCK).run();

        // Quitamos el "> " que se imprime al principio de línea antes de cada comando
        return output.toString().replaceAll("(?m)^(> )+", "");
    }

    private String lines(String... lines) {
        StringBuilder text = new StringBuilder();
        for (String line : lines) {
            text.append(line).append(lineSeparator());
        }
        return text.toString();
    }

    @Test
    public void helpShowsTheAvailableCommands() {
        assertEquals(lines(
                "Commands:",
                "  view by project",
                "  view by date",
                "  view by deadline",
                "  add project <project name>",
                "  add task <project name> <task description>",
                "  add task <project name> --id <task ID> <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  deadline <task ID> <date as yyyy-MM-dd>",
                "  today",
                "  delete <task ID>",
                ""), run("help"));
    }

    @Test
    public void unknownCommandShowsAnError() {
        assertEquals(lines("I don't know what the command \"foo\" is."), run("foo"));
    }

    @Test
    public void viewByProjectListsTasksGroupedByProject() {
        assertEquals(lines(
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "training",
                "    [ ] 3: Four Elements of Simple Design",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "view by project"));
    }

    @Test
    public void checkAndUncheckChangeTheStateOfATask() {
        assertEquals(lines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                "",
                "secrets",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 2: Destroy all humans.",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check 1",
                "view by project",
                "uncheck 1",
                "view by project"));
    }

    @Test
    public void addingATaskToAMissingProjectShowsAnError() {
        assertEquals(lines("Could not find a project with the name \"nope\"."),
                run("add task nope Something"));
    }

    @Test
    public void checkingAMissingTaskShowsAnError() {
        assertEquals(lines("Could not find a task with an ID of 99."), run("check 99"));
    }

    @Test
    public void deadlineIsAssignedWithoutPrintingAnything() {
        assertEquals("", run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-05"));
    }

    @Test
    public void deadlineOfAMissingTaskShowsAnError() {
        assertEquals(lines("Could not find a task with an ID of 99."), run("deadline 99 2026-12-05"));
    }

    @Test
    public void deadlineWithAnInvalidDateShowsAnError() {
        assertEquals(lines("\"tomorrow\" is not a valid date. Use the format yyyy-MM-dd."), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 tomorrow"));
    }

    @Test
    public void deadlineWithMissingArgumentsShowsTheUsage() {
        assertEquals(lines("Usage: deadline <task ID> <date as yyyy-MM-dd>"), run("deadline 1"));
    }

    @Test
    public void todayListsPendingTasksWhoseDeadlineIsToday() {
        assertEquals(lines(
                "2026-12-04",
                "    [ ] 1: Eat more donuts.",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Take a nap.",
                "add task secrets Done already.",
                "deadline 1 2026-12-04",
                "deadline 2 2026-12-05",
                "deadline 4 2026-12-04",
                "check 4",
                "today"));
    }

    @Test
    public void todayExplainsWhenThereAreNoTasks() {
        assertEquals(lines("No tasks due today."), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "today"));
    }

    @Test
    public void tasksCanHaveCustomIds() {
        assertEquals(lines(
                "secrets",
                "    [x] donuts: Eat more donuts.",
                "    [ ] 1: Destroy all humans.",
                ""), run(
                "add project secrets",
                "add task secrets --id donuts Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check donuts",
                "view by project"));
    }

    @Test
    public void customIdsCannotHaveSpecialCharacters() {
        String error = "Invalid task ID \"my-id\". Use only letters and digits (no spaces or special characters).";
        assertEquals(lines(error), run(
                "add project secrets",
                "add task secrets --id my-id Eat more donuts."));
    }

    @Test
    public void customIdsCannotBeRepeated() {
        assertEquals(lines("A task with the ID \"a1\" already exists."), run(
                "add project secrets",
                "add task secrets --id a1 First",
                "add task secrets --id a1 Second"));
    }

    @Test
    public void automaticIdsSkipTheOnesAlreadyUsed() {
        assertEquals(lines(
                "secrets",
                "    [ ] 1: Custom one",
                "    [ ] 2: Automatic",
                ""), run(
                "add project secrets",
                "add task secrets --id 1 Custom one",
                "add task secrets Automatic",
                "view by project"));
    }

    @Test
    public void addTaskWithMissingDescriptionShowsTheUsage() {
        assertEquals(lines("Usage: add task <project name> [--id <task ID>] <task description>"), run(
                "add project secrets",
                "add task secrets --id a1"));
    }

    @Test
    public void deleteRemovesTheTask() {
        assertEquals(lines(
                "secrets",
                "    [ ] 2: Destroy all humans.",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "delete 1",
                "view by project"));
    }

    @Test
    public void deleteWorksWithCustomIds() {
        assertEquals(lines("secrets", ""), run(
                "add project secrets",
                "add task secrets --id donuts Eat more donuts.",
                "delete donuts",
                "view by project"));
    }

    @Test
    public void deletedTasksCannotBeFoundAnymore() {
        assertEquals(lines("Could not find a task with an ID of 1."), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "delete 1",
                "check 1"));
    }

    @Test
    public void deleteOfAMissingTaskShowsAnError() {
        assertEquals(lines("Could not find a task with an ID of 99."), run("delete 99"));
    }

    @Test
    public void deleteWithoutIdShowsTheUsage() {
        assertEquals(lines("Usage: delete <task ID>"), run("delete"));
    }

    @Test
    public void theOldShowCommandDoesNotExistAnymore() {
        assertEquals(lines("I don't know what the command \"show\" is."), run("show"));
    }

    @Test
    public void viewByProjectKeepsShowingEmptyProjects() {
        assertEquals(lines("secrets", ""), run("add project secrets", "view by project"));
    }

    @Test
    public void viewByDateGroupsTasksByTheDayTheyWereCreated() {
        assertEquals(lines(
                "2026-12-04",
                "    [ ] 1: Eat more donuts.",
                "    [x] 2: Take a nap.",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Take a nap.",
                "check 2",
                "view by date"));
    }

    @Test
    public void viewByDeadlineGroupsTasksByDeadlineAndPutsTasksWithoutDeadlineLast() {
        assertEquals(lines(
                "2026-12-05",
                "    [ ] 2: Destroy all humans.",
                "",
                "2026-12-24",
                "    [ ] 1: Eat more donuts.",
                "    [ ] 4: Wrap gifts.",
                "",
                "No deadline",
                "    [ ] 3: Take a nap.",
                ""), run(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Take a nap.",
                "add task secrets Wrap gifts.",
                "deadline 1 2026-12-24",
                "deadline 2 2026-12-05",
                "deadline 4 2026-12-24",
                "view by deadline"));
    }

    @Test
    public void viewWithoutAValidCriterionShowsTheUsage() {
        assertEquals(lines("Usage: view by <project|date|deadline>", "Usage: view by <project|date|deadline>"),
                run("view", "view by color"));
    }
}
