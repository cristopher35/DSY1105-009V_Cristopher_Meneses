package com.cimuc.proyectos;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "proyectos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título admite hasta 150 caracteres")
    private String titulo;

    @NotBlank(message = "La línea de investigación es obligatoria")
    private String lineaInvestigacion;

    @NotBlank(message = "La descripción corta es obligatoria")
    @Size(max = 300, message = "La descripción corta admite hasta 300 caracteres")
    private String descripcionCorta;

    @NotBlank(message = "La descripción completa es obligatoria")
    @Size(max = 2000, message = "La descripción completa admite hasta 2000 caracteres")
    @Column(length = 2000)
    private String descripcionCompleta;

    @NotBlank(message = "El líder es obligatorio")
    private String lider;

    @NotBlank(message = "El año es obligatorio")
    private String anio;
}
