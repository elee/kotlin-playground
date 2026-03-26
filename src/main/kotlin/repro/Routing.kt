package repro

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Reproducer for Ktor OpenAPI compiler plugin crash (variant of KTOR-9305).
 *
 * When codeInferenceEnabled=true (default), the Ktor compiler plugin's IR
 * transformations cause the JVM backend to crash with:
 *   IllegalStateException: No mapping for symbol: VAR name:contentType
 *
 * Environment: Ktor 3.4.1, Kotlin 2.3.10
 * ktor-compiler-plugin:3.4.1 on kotlinCompilerPluginClasspath
 */

interface SomeService {
    fun getData(): String
}

suspend fun ApplicationCall.respondWithContentType() {
    val contentType = if (request.queryParameters["format"] == "html") {
        ContentType.Text.Html
    } else {
        ContentType.Application.Json
    }
    respondText("data", contentType)
}

fun Route.myHandler(
    serviceA: SomeService,
    serviceB: SomeService,
    serviceC: SomeService,
    serviceD: SomeService,
    serviceE: SomeService,
    serviceF: SomeService,
    serviceG: SomeService,
    serviceH: SomeService,
    serviceI: SomeService,
) {
    route("/items") {
        get {
            call.respond(serviceA.getData())
        }
        route("/{id}") {
            get {
                call.respond(serviceB.getData())
            }
            get("/log/{logName...}") {
                val logNameParts = call.parameters.getAll("logName")!!

                if (logNameParts.lastOrNull() == "pretty") {
                    val html = call.request.accept()?.contains("text/html") ?: false
                    val contentType = if (html) {
                        ContentType.Text.Html
                    } else {
                        ContentType.Text.Plain
                    }
                    call.respondText(serviceC.getData(), contentType)
                    return@get
                }

                call.respondWithContentType()
            }
            post("/cancel") {
                call.respond(serviceD.getData())
            }
            post("/stop") {
                call.respond(serviceE.getData())
            }
            get("/findings") {
                call.respond(serviceF.getData())
            }
            post("/findings") {
                val body = call.receiveText()
                call.respond(serviceG.getData() + body)
            }
            get("/status") {
                call.respond(serviceH.getData())
            }
            delete {
                call.respond(serviceI.getData())
            }
        }
    }
}

fun Application.configureRouting() {
    routing {
        route("/api") {
            myHandler(
                serviceA = object : SomeService { override fun getData() = "a" },
                serviceB = object : SomeService { override fun getData() = "b" },
                serviceC = object : SomeService { override fun getData() = "c" },
                serviceD = object : SomeService { override fun getData() = "d" },
                serviceE = object : SomeService { override fun getData() = "e" },
                serviceF = object : SomeService { override fun getData() = "f" },
                serviceG = object : SomeService { override fun getData() = "g" },
                serviceH = object : SomeService { override fun getData() = "h" },
                serviceI = object : SomeService { override fun getData() = "i" },
            )
        }
    }
}
