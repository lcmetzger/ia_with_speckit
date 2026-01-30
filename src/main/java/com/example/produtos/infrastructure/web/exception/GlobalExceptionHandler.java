package com.example.produtos.infrastructure.web.exception;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.produtos.shared.exception.ErrorResponse;
import com.example.produtos.shared.exception.ProdutoDuplicadoException;
import com.example.produtos.shared.exception.ProdutoNotFoundException;
import com.example.produtos.shared.exception.RelatorioNotFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

/**
 * Handler global de exceções para tratamento centralizado de erros da API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @ExceptionHandler(ProdutoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProdutoNotFound(
            ProdutoNotFoundException ex, HttpServletRequest request) {
        logger.warn("Produto não encontrado: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/produto-not-found",
            "Not Found",
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(RelatorioNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleRelatorioNotFound(
            RelatorioNotFoundException ex, HttpServletRequest request) {
        logger.warn("Relatório não encontrado: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/relatorio-not-found",
            "Not Found",
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(ProdutoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> handleProdutoDuplicado(
            ProdutoDuplicadoException ex, HttpServletRequest request) {
        logger.warn("Tentativa de criar/atualizar produto duplicado: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/produto-duplicado",
            "Conflict",
            HttpStatus.CONFLICT.value(),
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        logger.warn("Erro de validação: {}", ex.getBindingResult().getAllErrors());
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        StringBuilder detailMessage = new StringBuilder();
        
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            validationErrors.add(new ErrorResponse.ValidationError(fieldName, errorMessage));
            if (detailMessage.length() > 0) {
                detailMessage.append("; ");
            }
            detailMessage.append(errorMessage);
        });
        
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/validation-error",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            detailMessage.length() > 0 ? detailMessage.toString() : "Erro de validação nos dados fornecidos",
            request.getRequestURI()
        );
        error.setValidationErrors(validationErrors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        StringBuilder detailMessage = new StringBuilder();
        
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            validationErrors.add(new ErrorResponse.ValidationError(fieldName, errorMessage));
            if (detailMessage.length() > 0) {
                detailMessage.append("; ");
            }
            detailMessage.append(errorMessage);
        }
        
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/validation-error",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            detailMessage.length() > 0 ? detailMessage.toString() : "Erro de validação nos dados fornecidos",
            request.getRequestURI()
        );
        error.setValidationErrors(validationErrors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handlePropertyReference(
            PropertyReferenceException ex, HttpServletRequest request) {
        logger.warn("Propriedade inválida para ordenação: {}", ex.getPropertyName());
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/invalid-property",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            "Campo inválido para ordenação: '" + ex.getPropertyName() + "'. Campos válidos: nome, preco, quantidadeEstoque, dataCriacao, dataAtualizacao",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(InvalidUuidException.class)
    public ResponseEntity<ErrorResponse> handleInvalidUuid(
            InvalidUuidException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/invalid-uuid",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        logger.warn("Argumento inválido: {}", ex.getMessage());
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/invalid-argument",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            ex.getMessage(),
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        logger.error("Erro ao ler mensagem HTTP (binding JSON): {}", ex.getMessage(), ex);
        logger.error("Content-Type recebido: {}", request.getContentType());
        logger.error("Content-Length: {}", request.getContentLength());
        
        String message = "Erro ao processar JSON da requisição. Verifique o formato dos dados.";
        if (ex.getCause() != null) {
            message += " Detalhes: " + ex.getCause().getMessage();
        }
        
        // Se o erro for relacionado a binding (campos não encontrados), dar mensagem mais específica
        if (ex.getMessage() != null && ex.getMessage().contains("Required request body")) {
            message = "Corpo da requisição está ausente ou vazio. Verifique se o JSON está sendo enviado corretamente.";
        }
        
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/invalid-json",
            "Bad Request",
            HttpStatus.BAD_REQUEST.value(),
            message,
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(java.io.IOException.class)
    public ResponseEntity<ErrorResponse> handleIOException(
            java.io.IOException ex, HttpServletRequest request) {
        logger.error("Erro durante geração de PDF: {}", ex.getMessage(), ex);
        
        // Mensagem descritiva para o cliente sem expor detalhes sensíveis
        String mensagem = "Erro ao gerar relatório PDF. Por favor, tente novamente.";
        if (ex.getMessage() != null && ex.getMessage().contains("fontes")) {
            mensagem = "Erro ao gerar relatório PDF devido a problema com fontes. Contate o suporte.";
        } else if (ex.getMessage() != null && ex.getMessage().contains("memória") || 
                   ex.getMessage() != null && ex.getMessage().contains("memory")) {
            mensagem = "Erro ao gerar relatório PDF devido a limitação de memória. Tente com menos produtos.";
        }
        
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/pdf-generation-error",
            "Internal Server Error",
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            mensagem,
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {
        logger.error("Erro interno não tratado", ex);
        ErrorResponse error = new ErrorResponse(
            "https://api.produtos.com/problems/internal-server-error",
            "Internal Server Error",
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "Erro interno do servidor",
            request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
