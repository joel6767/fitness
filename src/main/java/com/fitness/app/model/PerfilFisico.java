package com.fitness.app.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "perfil_fisico")
@Getter
@Setter
@NoArgsConstructor
public class PerfilFisico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "peso_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "altura_cm", nullable = false, precision = 5, scale = 2)
    private BigDecimal alturaCm;

    @Column(nullable = false)
    private Integer edad;

    @Column(nullable = false, length = 1)
    private String sexo; // 'M' o 'F'

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal imc;

    @Column(name = "categoria_imc", nullable = false, length = 20)
    private String categoriaImc; // bajo_peso | normal | sobrepeso | obesidad

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();
}
