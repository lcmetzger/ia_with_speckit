package com.example.produtos.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * DTO para requisições de aumento percentual de preços em massa.
 */
public class AumentoPrecoRequest {
    
    @NotNull(message = "O campo 'percentual' é obrigatório")
    @DecimalMin(value = "0.01", inclusive = true, message = "O percentual deve ser maior que zero")
    private BigDecimal percentual;
    
    // Getters e Setters
    public BigDecimal getPercentual() {
        return percentual;
    }
    
    public void setPercentual(BigDecimal percentual) {
        this.percentual = percentual;
    }
}
