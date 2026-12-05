package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.ByCreationDate;
import com.codurance.training.tasks.domain.ByDeadline;
import com.codurance.training.tasks.domain.ByProject;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DomainException;
import com.codurance.training.tasks.domain.DueToday;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.Report;
import com.codurance.training.tasks.domain.TaskId;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Infraestructura: lee comandos de la consola, los convierte en objetos del dominio
 * (TaskId, ProjectName...) y escribe los resultados. Aquí sí se usan Strings.
 */
public final class TaskList {
    private static final String QUIT = "quit";
    private static final String ADD_TASK_USAGE = "Usage: add task <project name> [--id <task ID>] <task description>";

    private final Projects projects;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ReportPrinter printer;
    private final Clock clock;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out), Clock.systemDefaultZone());
    }

    // Este constructor permite a los tests darle otra entrada, otra salida y un reloj con fecha fija
    public TaskList(BufferedReader in, PrintWriter out, Clock clock) {
        this.in = in;
        this.out = out;
        this.clock = clock;
        this.projects = new Projects(clock);
        this.printer = new ReportPrinter(out);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command == null || command.equals(QUIT)) { // null = se acabó la entrada
                break;
            }
            try {
                execute(command);
            } catch (DomainException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "view":
                view(commandRest);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                projects.check(new TaskId(commandRest[1]));
                break;
            case "uncheck":
                projects.uncheck(new TaskId(commandRest[1]));
                break;
            case "deadline":
                deadline(commandRest);
                break;
            case "delete":
                delete(commandRest);
                break;
            case "today":
                today();
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            projects.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            addTask(subcommandRest[1]);
        }
    }

    // Formatos: "<project> <description>"  o  "<project> --id <ID> <description>"
    private void addTask(String arguments) {
        String[] projectAndRest = arguments.split(" ", 2);
        if (projectAndRest.length < 2) {
            out.println(ADD_TASK_USAGE);
            return;
        }
        ProjectName project = new ProjectName(projectAndRest[0]);
        String rest = projectAndRest[1];

        if (rest.startsWith("--id ")) {
            String[] idAndDescription = rest.substring("--id ".length()).split(" ", 2);
            if (idAndDescription.length < 2) {
                out.println(ADD_TASK_USAGE);
                return;
            }
            projects.addTask(project, new TaskId(idAndDescription[0]), new Description(idAndDescription[1]));
        } else {
            projects.addTask(project, new Description(rest));
        }
    }

    private void deadline(String[] commandRest) {
        String[] idAndDate = new String[0];
        if (commandRest.length == 2) {
            idAndDate = commandRest[1].split(" ");
        }
        if (idAndDate.length != 2) {
            out.println("Usage: deadline <task ID> <date as yyyy-MM-dd>");
            return;
        }
        try {
            Day day = new Day(LocalDate.parse(idAndDate[1]));
            projects.assignDeadline(new TaskId(idAndDate[0]), day);
        } catch (DateTimeParseException e) {
            out.printf("\"%s\" is not a valid date. Use the format yyyy-MM-dd.", idAndDate[1]);
            out.println();
        }
    }

    private void view(String[] commandRest) {
        String criterion = "";
        if (commandRest.length == 2) {
            criterion = commandRest[1];
        }
        if (criterion.equals("by project")) {
            printer.print(projects.view(new ByProject()));
        } else if (criterion.equals("by date")) {
            printer.print(projects.view(new ByCreationDate()));
        } else if (criterion.equals("by deadline")) {
            printer.print(projects.view(new ByDeadline()));
        } else {
            out.println("Usage: view by <project|date|deadline>");
        }
    }

    private void delete(String[] commandRest) {
        if (commandRest.length < 2) {
            out.println("Usage: delete <task ID>");
            return;
        }
        projects.delete(new TaskId(commandRest[1]));
    }

    private void today() {
        Report report = projects.view(new DueToday(Day.today(clock)));
        if (report.getSections().isEmpty()) {
            out.println("No tasks due today.");
        } else {
            printer.print(report);
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  add task <project name> --id <task ID> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date as yyyy-MM-dd>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
