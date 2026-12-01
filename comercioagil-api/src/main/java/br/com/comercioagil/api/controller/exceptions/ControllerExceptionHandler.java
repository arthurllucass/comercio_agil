package br.com.comercioagil.api.controller.exceptions;

import br.com.comercioagil.api.exceptions.ResourceAlreadyExistsException;
import br.com.comercioagil.api.exceptions.ResourceInUseException;
import br.com.comercioagil.api.exceptions.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<StandardError> resourceNotFound(ResourceNotFoundException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;

        StandardError error = new StandardError(
                System.currentTimeMillis(),
                status.value(),
                erro.getMessage(),
                "Não encontrado",
                request.getRequestURI());

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<StandardError> resourceAlreadyExists(
            ResourceAlreadyExistsException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;

        StandardError error = new StandardError(
                System.currentTimeMillis(),
                status.value(),
                erro.getMessage(),
                "Já existe um registro com esse dado",
                request.getRequestURI());

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(ResourceInUseException.class)
    public ResponseEntity<StandardError> resourceInUse(ResourceInUseException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;

        StandardError error = new StandardError(
                System.currentTimeMillis(),
                status.value(),
                erro.getMessage(),
                "Registro vinculado a outras operações",
                request.getRequestURI());

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> argumentNotValid(
            MethodArgumentNotValidException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        ValidationError error = new ValidationError(
                System.currentTimeMillis(),
                status.value(),
                "Dados inválidos",
                "Verifique os campos informados",
                request.getRequestURI());

        erro.getBindingResult()
                .getFieldErrors()
                .forEach(fieldError -> error.addError(
                        fieldError.getField(),
                        fieldError.isBindingFailure() ? "Valor inválido" : fieldError.getDefaultMessage()));

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<StandardError> argumentTypeMismatch(
            MethodArgumentTypeMismatchException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        StandardError error = new StandardError(
                System.currentTimeMillis(),
                status.value(),
                "Parâmetro inválido",
                "Verifique os dados informados no endereço da requisição",
                request.getRequestURI());

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<StandardError> messageNotReadable(
            HttpMessageNotReadableException erro, HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;

        StandardError error = new StandardError(
                System.currentTimeMillis(),
                status.value(),
                "Corpo da requisição inválido",
                "Verifique o formato dos dados enviados",
                request.getRequestURI());

        return ResponseEntity.status(status).body(error);
    }
}
