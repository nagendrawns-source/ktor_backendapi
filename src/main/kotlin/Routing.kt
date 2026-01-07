package com.mybackend

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {

    val users = mutableListOf<User>()
    var idCounter = 1

    // Initial dummy user
    users.add(
        User(
            id = idCounter++,
            name = "Nishant",
            email = "nishant@gmail.com"
        )
    )

    routing {

        // Health check
        get("/") {
            call.respond(ApiResponse("Server running"))
        }

        // ✅ GET all users
        get("/users") {
            call.respond(users)
        }

        // ✅ POST create user
        post("/users") {

            val request = call.receive<User>()

            val newUser = User(
                id = idCounter++,
                name = request.name,
                email = request.email
            )

            users.add(newUser)

            call.respond(HttpStatusCode.Created, newUser)
        }

        // ✅ PUT update user
        put("/users/{id}") {

            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse("Invalid user id")
                )
                return@put
            }

            val request = call.receive<User>()
            val user = users.find { it.id == id }

            if (user == null) {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse("User not found")
                )
                return@put
            }

            user.name = request.name
            user.email = request.email

            call.respond(HttpStatusCode.OK, user)
        }

        // ✅ DELETE user (query param)
        delete("/users") {

            val id = call.request.queryParameters["id"]?.toIntOrNull()

            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ApiResponse("Invalid or missing id")
                )
                return@delete
            }

            val removed = users.removeIf { it.id == id }

            if (removed) {
                call.respond(ApiResponse("User deleted"))
            } else {
                call.respond(
                    HttpStatusCode.NotFound,
                    ApiResponse("User not found")
                )
            }
        }
    }
}
