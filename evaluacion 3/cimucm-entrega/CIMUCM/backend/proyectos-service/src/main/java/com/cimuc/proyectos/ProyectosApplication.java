package com.cimuc.proyectos;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ProyectosApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProyectosApplication.class, args);
    }

    // Carga proyectos de ejemplo solo si la tabla está vacía
    @Bean
    CommandLineRunner cargarDatosIniciales(ProyectoRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Proyecto(null, "Torre Experimental Peñuelas", "Edificación en Altura",
                        "Pionero edificio de madera en altura con monitoreo sísmico.",
                        "Investigación aplicada para analizar el comportamiento dinámico, térmico y estructural de edificios construidos en madera contralaminada (CLT).",
                        "Dr. Juan José Ugarte", "2024"));
                repo.save(new Proyecto(null, "Vivienda Social Sustentable", "Sustentabilidad y Clima",
                        "Soluciones habitacionales de alta eficiencia energética.",
                        "Desarrollo de prototipos industrializados en madera para reducir la huella de carbono y los tiempos de construcción en soluciones sociales.",
                        "Dra. Francisca Latorre", "2025"));
                repo.save(new Proyecto(null, "Biomateriales y Adhesivos Verdes", "Tecnología de Materiales",
                        "Resinas ecológicas a partir de cortezas forestales.",
                        "Reemplazo de adhesivos sintéticos por compuestos biobasados de baja emisión para tableros y vigas laminadas.",
                        "Ing. Carlos Morales", "2024"));
            }
        };
    }
}
