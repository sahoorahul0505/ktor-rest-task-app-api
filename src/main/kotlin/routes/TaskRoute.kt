package com.example.routes

import com.example.model.Priority
import com.example.model.Task
import com.example.repository.TaskRepository
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import io.ktor.util.reflect.TypeInfo
import kotlinx.serialization.SerializationException
import java.nio.channels.IllegalSelectorException

fun Application.taskRoute() {
    routing {
        route("/tasks") {// This is the common prefix path for all methods

            // Get all tasks
            get {
                // store the returned data of getAllTasks method from TaskRepository
                val response = TaskRepository.getAllTasks()
                // Respond back the data to the client (web/app)
                call.respond(response)
            }

            // get tasks by their priority
            get("/byPriority/{priority?}") { // {priority?} = this is the parameter
                // Then extract the paramere from the path
                // Use the call.parameter[]
                val priorityAsParam = call.parameters["priority"]
                // Then check if the parameter is empty or not
                if (priorityAsParam == null) {
                    // If null, respond back an HttpStatusCode.BadRequest
                    call.respond(
                        HttpStatusCode.BadRequest,
                        "Please pass the value of priority \n eg. byPriority/Low or Medium or High or Vital"
                    )
                    // return the get method
                    return@get // necessary for termination of if block
                }
                // Then if the parameter is not null,
                // Then use try catch for better error handling
                try {
                    // First convert the parameter text as enum class Priority value
                    // Because the parameters[] returns a nullable String? value
                    // Use <enum class name>.valueOf(value = ?) method and store it in a variable
                    // use try catch for invalid value pass
                    val priority = try {
                        Priority.valueOf(priorityAsParam)
                    } catch (ex: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid priority value, please check typo Low👍, LOW ❌")
                        return@get // necessary for termination of error
                    }
                    // Then store the getTasksByPriority returned data in a variable
                    val response = TaskRepository.getTasksByPriority(priority = priority)
                    // Then check the tasks of value priority, it exists or not
                    if (response.isEmpty()) {
                        // respond back to the client an HttpStatus message
                        call.respond(HttpStatusCode.NotFound, "No task found with priority $priority")
                        return@get // necessary for termination of if block
                    }
                    // if existed, respond back to the client the data
                    call.respond(response)

                } catch (ex: IllegalArgumentException) {
                    // respond back to the client an exception
                    call.respond(HttpStatusCode.BadRequest, ex)
                }
            }

            // Get the task by the name of it
            get("/byName/{taskName?}") {
                // Extract the paramere from the path
                val nameAsParam = call.parameters["taskName"] // Note* give the value, the same as you defined in a path
                // Check if the parameter is null or not
                if (nameAsParam == null) {
                    // if null, respond back an Http message to the client
                    call.respond(HttpStatusCode.BadRequest, "Please pass the value of name \n eg. byName/taskName")
                    return@get // necessary for termination of if block
                }

                // if not null,
                // Then use try catch for better error handling
                try {
                    val response = TaskRepository.getTaskByName(name = nameAsParam)
                    // check if the data existed or not
                    if (response == null) {
                        call.respond(HttpStatusCode.NotFound, "No task found with name $nameAsParam")
                        return@get // necessary for termination of if block
                    }
                    // if existed, respond back the data to the client
                    call.respond(response)

                } catch (ex: IllegalArgumentException) {
                    call.respond(HttpStatusCode.BadRequest, ex)
                }
            }

            // For adding a task
            post { // same route as a root path
                // the post-method ot post-request has a body
                // remember to pass value inside Body as Raw JSON syntax
                // use try catch for better error handling
                try {
                    // kotlinx.serialization framework is used to convert the body of the request into a Task object
                    val taskToAdd = call.receive<Task>()
                    TaskRepository.addTask(taskToAdd)
                    call.respond(HttpStatusCode.Created, "New task added")
                } catch (ex: IllegalStateException) {
                    call.respond(HttpStatusCode.BadRequest, ex.message ?: "Unknown error")
                } catch (ex: SerializationException) { // If the deserialization process fails, the server will need to handle a SerializationException
                    call.respond(HttpStatusCode.BadRequest, ex.message ?: "Unknow error")
                }
            }

            // For removing the task by name
            delete("/removeTaskByName/{task-name?}") {
                // extract the task-name from request
                val taskNameAsParam = call.parameters["task-name"]
                // check is the parameter null or not
                if (taskNameAsParam == null) {
                    call.respond(HttpStatusCode.BadRequest, "Please pass the task name")
                    return@delete
                }

                val response = TaskRepository.removeTaskByName(name = taskNameAsParam)
                if (response) {
                    call.respond(HttpStatusCode.OK, "Task with name $taskNameAsParam removed successfully")
                }else{
                    call.respond(HttpStatusCode.NotFound, "Task with name $taskNameAsParam not found")
                }
            }

            // update the whole task
            put("/updateTask") {
                try {
                    val taskToUpdate = call.receive<Task>()
                    val updated = TaskRepository.updateTask(taskToUpdate)
                    if (updated){
                        call.respond(HttpStatusCode.OK, "Task: ${taskToUpdate.name}' updated successfully")
                    }else{
                        call.respond(HttpStatusCode.NotFound, "Task ${taskToUpdate.name}' not found")
                    }

                }catch (ex: SerializationException){
                    call.respond(HttpStatusCode.BadRequest, "Invalid task data: ${ex.message}")
                }catch (ex: Exception){
                    call.respond(HttpStatusCode.InternalServerError, "Error: ${ex.message}")
                }
            }
        }
    }
}



























