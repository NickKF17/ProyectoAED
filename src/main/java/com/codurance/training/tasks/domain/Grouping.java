package com.codurance.training.tasks.domain;

/**
 * Una forma de agrupar tareas para mostrarlas. Para añadir una vista nueva
 * solo hay que crear una clase nueva que implemente esta interfaz
 * (no hace falta tocar Projects).
 */
public interface Grouping {

    /** Se avisa de que empieza un proyecto (por defecto no hace nada). */
    default void startProject(ProjectName project) {
    }

    /** Se le entrega cada tarea con el proyecto al que pertenece. */
    void include(ProjectName project, Task task);

    /** Devuelve el resultado ya agrupado, listo para imprimir. */
    Report report();
}
