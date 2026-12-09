package soia.authezat.app.handlers

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import soia.authezat.infra.asvault.exceptions.EmptyResultException
import java.time.Instant

@RestControllerAdvice
class EmptyResultExceptionHandler {

    @ExceptionHandler(EmptyResultException::class)
    fun handleEmptyResult(e: EmptyResultException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(
            HttpStatus.NO_CONTENT,
            e.message ?: "empty resultset"
        ).apply {
            title = "No Content"
            setProperty("timestamp", Instant.now().toString())
        }
    }

}