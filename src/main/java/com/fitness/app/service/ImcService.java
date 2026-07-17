package com.fitness.app.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Service
public class ImcService {

    /**
     * Calcula el IMC: peso (kg) / altura (m) al cuadrado.
     */
    public BigDecimal calcularImc(BigDecimal pesoKg, BigDecimal alturaCm) {
        BigDecimal alturaM = alturaCm.divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
        BigDecimal alturaAlCuadrado = alturaM.multiply(alturaM);
        return pesoKg.divide(alturaAlCuadrado, 2, RoundingMode.HALF_UP);
    }

    /**
     * Clasifica el IMC en una categoria, usando los rangos estandar de la OMS.
     */
    public String categorizarImc(BigDecimal imc) {
        double valor = imc.doubleValue();
        if (valor < 18.5) return "bajo_peso";
        if (valor < 25.0) return "normal";
        if (valor < 30.0) return "sobrepeso";
        return "obesidad";
    }
}
