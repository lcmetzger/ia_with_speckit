package com.example.produtos.shared.exception;

import java.util.List;

/**
 * DTO para respostas de erro padronizadas da API seguindo RFC 7807 Problem Details.
 * 
 * Campos obrigatórios RFC 7807:
 * - type: URI identificando o tipo de problema
 * - title: Título resumido do problema
 * - status: Código HTTP
 * - detail: Descrição detalhada do problema
 * - instance: URI específica da ocorrência
 */
public class ErrorResponse {
    
    private String type;
    private String title;
    private int status;
    private String detail;
    private String instance;
    private List<ValidationError> validationErrors;
    
    public ErrorResponse() {
        // Default type para problemas genéricos da API
        this.type = "about:blank";
    }
    
    public ErrorResponse(int status, String title, String detail, String instance) {
        this();
        this.status = status;
        this.title = title;
        this.detail = detail;
        this.instance = instance;
    }
    
    public ErrorResponse(String type, String title, int status, String detail, String instance) {
        this.type = type != null ? type : "about:blank";
        this.title = title;
        this.status = status;
        this.detail = detail;
        this.instance = instance;
    }
    
    // Getters e Setters (RFC 7807)
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type != null ? type : "about:blank";
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public String getDetail() {
        return detail;
    }
    
    public void setDetail(String detail) {
        this.detail = detail;
    }
    
    public String getInstance() {
        return instance;
    }
    
    public void setInstance(String instance) {
        this.instance = instance;
    }
    
    public List<ValidationError> getValidationErrors() {
        return validationErrors;
    }
    
    public void setValidationErrors(List<ValidationError> validationErrors) {
        this.validationErrors = validationErrors;
    }
    
    // Método de conveniência para compatibilidade com código existente
    @Deprecated
    public void setDetails(List<ValidationError> details) {
        this.validationErrors = details;
    }
    
    /**
     * Classe interna para erros de validação.
     */
    public static class ValidationError {
        private String field;
        private String message;
        
        public ValidationError(String field, String message) {
            this.field = field;
            this.message = message;
        }
        
        public String getField() {
            return field;
        }
        
        public void setField(String field) {
            this.field = field;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
