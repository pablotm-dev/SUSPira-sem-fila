package br.com.susfila.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a health unit (hospital, clinic, etc.)
 */
@Entity
@Table(name = "health_units")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthUnitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;
}