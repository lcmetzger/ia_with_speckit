package com.example.produtos.application.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para validação de AumentoPrecoRequest.
 */
@DisplayName("AumentoPrecoRequest Validation Tests")
class AumentoPrecoRequestTest {
    
    private static Validator validator;
    
    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    
    @Test
    @DisplayName("Deve aceitar percentual válido maior que zero")
    void deveAceitarPercentualValido() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("10.5"));
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).isEmpty();
    }
    
    @Test
    @DisplayName("Deve rejeitar percentual nulo")
    void deveRejeitarPercentualNulo() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(null);
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
            .contains("obrigatório");
    }
    
    @Test
    @DisplayName("Deve rejeitar percentual zero")
    void deveRejeitarPercentualZero() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(BigDecimal.ZERO);
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
            .contains("maior que zero");
    }
    
    @Test
    @DisplayName("Deve rejeitar percentual negativo")
    void deveRejeitarPercentualNegativo() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("-5.0"));
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
            .contains("maior que zero");
    }
    
    @Test
    @DisplayName("Deve aceitar percentual com duas casas decimais")
    void deveAceitarPercentualComDuasCasasDecimais() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("10.50"));
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).isEmpty();
    }
    
    @Test
    @DisplayName("Deve aceitar percentual mínimo válido (0.01)")
    void deveAceitarPercentualMinimo() {
        AumentoPrecoRequest request = new AumentoPrecoRequest();
        request.setPercentual(new BigDecimal("0.01"));
        
        Set<ConstraintViolation<AumentoPrecoRequest>> violations = validator.validate(request);
        
        assertThat(violations).isEmpty();
    }
}
