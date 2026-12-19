package tn.projet.spring.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Outdoor sports field (football, basketball...) equipped with occupancy and soil-moisture sensors. */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String location;

    /** Maximum number of people allowed at the same time. */
    @Min(1)
    private int capacity;

    /** Football, basketball, tennis... */
    private String type;

    /** Current number of people on the field, reported by the PIR sensors. */
    @Column(name = "terrain_count")
    @JsonProperty("terrain_count")
    private int currentOccupancy;

    /** Soil moisture in percent, reported by the moisture sensor. */
    @Column(name = "soil_moisture")
    @JsonProperty("soil_moisture")
    private int soilMoisture;

    public boolean isFull() {
        return currentOccupancy >= capacity;
    }
}
