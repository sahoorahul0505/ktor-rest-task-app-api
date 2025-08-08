package com.example.repository

import com.example.model.Priority
import com.example.model.Task

object TaskRepository {

    private val tasksList = mutableListOf(
        Task(name = "GoToGym", description = "Daily gym going", priority = Priority.High),
        Task(name = "GoToSleep", description = "Daily sleep 6hr", priority = Priority.Medium),
        Task(name = "GoToHome", description = "Daily home not going", priority = Priority.Low),
        Task(name = "GoToBath", description = "Daily bath not going", priority = Priority.Low),
    )

    // get all tasks
    fun getAllTasks(): List<Task> {
        return tasksList
    }

    // get Tasks by their priority value
    fun getTasksByPriority(priority: Priority): List<Task> {
        val result = tasksList.filter {
            it.priority == priority
        }
        return result
    }

    // get a Task by the name
    fun getTaskByName(name: String): Task? {
        val result = tasksList.find {
            it.name.equals(name, ignoreCase = true)
        }
        return result
    }

    // add a Task
    fun addTask(task: Task) {
        // check if the name already exists or not
        if (getTaskByName(task.name) != null) {
            // if yes, throw an error
            throw IllegalStateException("The ${task.name} name already assigned to another task")
        }
        // if no,
        // add to the tasks
        tasksList.add(task)
    }

    // delete or remove task
    fun removeTaskByName(name: String): Boolean {
        val result = tasksList.removeIf {
            it.name == name
        }
        return result
    }

    // update task
    fun updateTask(task: Task): Boolean {
        val nameIndex = tasksList.indexOfFirst { // index of name in tasksList
            it.name == task.name
        }
        return if (nameIndex != -1) { // -1 refers to not exist in general
            tasksList[nameIndex] = task
            true
        } else {
            false
        }
    }

}