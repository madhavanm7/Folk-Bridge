package com.folkbridge.common.exception;

import com.folkbridge.common.dto.ApiError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link GlobalExceptionHandler}.
 * Verifies the standard error shape: {timestamp, status, error, message, path, fieldErrors[]}.
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private WebRequest request(String uri) {
        MockHttpServletRequest httpRequest = new MockHttpServletRequest("GET", uri);
        return new ServletWebRequest(httpRequest);
    }

    private <T> T body(ResponseEntity<T> resp) {
        return resp.getBody();
    }

    @Test
    @DisplayName("validation errors return 400 with fieldErrors")
    void validationError() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("registerRequest", "email", "must be well-formed");
        when(bindingResult.getFieldErrors()).thenReturn(java.util.List.of(fieldError));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiError> resp = handler.handleValidation(ex, request("/api/auth/register"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        ApiError error = body(resp);
        assertThat(error.status()).isEqualTo(400);
        assertThat(error.error()).isEqualTo("Validation failed");
        assertThat(error.path()).isEqualTo("/api/auth/register");
        assertThat(error.timestamp()).isGreaterThan(0);
        assertThat(error.fieldErrors()).hasSize(1);
        assertThat(error.fieldErrors().get(0).field()).isEqualTo("email");
    }

    @Test
    @DisplayName("resource not found returns 404")
    void notFound() {
        ResponseEntity<ApiError> resp = handler.handleNotFound(
                new ResourceNotFoundException("Performer not found: 42"), request("/api/performers/42"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        ApiError error = body(resp);
        assertThat(error.status()).isEqualTo(404);
        assertThat(error.error()).isEqualTo("Not found");
        assertThat(error.message()).isEqualTo("Performer not found: 42");
        assertThat(error.path()).isEqualTo("/api/performers/42");
        assertThat(error.fieldErrors()).isEmpty();
    }

    @Test
    @DisplayName("no such element returns 404")
    void noSuchElement() {
        ResponseEntity<ApiError> resp = handler.handleNoSuchElement(
                new NoSuchElementException("missing"), request("/api/art-forms/7"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(body(resp).status()).isEqualTo(404);
    }

    @Test
    @DisplayName("data integrity violation returns 409")
    void conflict() {
        ResponseEntity<ApiError> resp = handler.handleDataIntegrity(
                new DataIntegrityViolationException("duplicate"), request("/api/auth/register"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(body(resp).error()).isEqualTo("Conflict");
    }

    @Test
    @DisplayName("access denied returns 403")
    void forbidden() {
        ResponseEntity<ApiError> resp = handler.handleAccessDenied(
                new AccessDeniedException("Access denied"), request("/api/festivals/3"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(body(resp).error()).isEqualTo("Forbidden");
    }

    @Test
    @DisplayName("authentication failure returns 401")
    void unauthenticated() {
        ResponseEntity<ApiError> resp = handler.handleAuthentication(
                new BadCredentialsException("Invalid token"), request("/api/recommendations/performers"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(body(resp).error()).isEqualTo("Unauthorized");
    }

    @Test
    @DisplayName("generic exception returns 500")
    void generic() {
        ResponseEntity<ApiError> resp = handler.handleGeneric(new IllegalStateException("boom"), request("/api/x"));
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(body(resp).error()).isEqualTo("Internal server error");
    }
}
