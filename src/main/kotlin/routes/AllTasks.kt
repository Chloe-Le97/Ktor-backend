package com.example.routes

import io.ktor.http.ContentType
import io.ktor.server.response.respondText
import io.ktor.server.routing.*

import com.example.models.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respond
import org.slf4j.LoggerFactory

fun Route.getAllTasks() {
    val logger = LoggerFactory.getLogger("TaskDebug")

    get("/tasks"){
       val tasks = TaskRepository.allTasks()
        call.respondText(
            contentType = ContentType.parse("text/html"),
            text = tasks.tasksAsTable()
        )
    }

    get("/tasks/byPriority/{priority?}") {
        val priorityAsText = call.parameters["priority"]
        if(priorityAsText == null) {
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        try{
            val priority = Priority.valueOf(priorityAsText)
            val tasks = TaskRepository.tasksByPriority(priority)

            if(tasks.isEmpty()){
                call.respond(HttpStatusCode.NotFound)
                return@get
            }

            call.respondText(
                contentType = ContentType.parse("text/html"),
                text = tasks.tasksAsTable()
            )

        }catch(e:IllegalArgumentException){
            call.respond(HttpStatusCode.BadRequest)
        }
    }

    get("/tasks/byName/{taskName}") {
        val name = call.parameters["taskName"]
        logger.debug("Received taskName: $name")
        if(name == null){
            call.respond(HttpStatusCode.BadRequest)
            return@get
        }

        val task = TaskRepository.taskByName(name)

        if(task == null){
            call.respond(HttpStatusCode.NotFound)
            return@get
        }

        call.respondText(
            contentType = ContentType.parse("text/html"),
            text = listOf(task).tasksAsTable()
        )
    }

    post("/tasks"){
        val formContent = call.receiveParameters()

        val params = Triple(
            formContent["name"] ?: "",
            formContent["description"] ?: "",
            formContent["priority"] ?: "",
        )

        if(params.toList().any{it.isEmpty()}){
            call.respond(HttpStatusCode.BadRequest)
            return@post
        }

        try{
            val priority = Priority.valueOf(params.third)
            TaskRepository.addTask(
                Task(
                    params.first,
                    params.second,
                    priority
                )
            )

            call.respond(HttpStatusCode.NoContent)
        }catch (ex: IllegalArgumentException) {
            call.respond(HttpStatusCode.BadRequest)
        } catch (ex: IllegalStateException) {
            call.respond(HttpStatusCode.BadRequest)
        }
    }
}