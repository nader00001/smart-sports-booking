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

/** Indoor gym / fitness room equipped with occupancy sensors. */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Gymnasium {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    private String location;

    /** Maximum number of people allowed at the same time. */
    @Min(1)
    private Integer capacity;

    /** Gymnase, salle de fitness... */
    private String type;

    /** Current number of people in the gym, reported by the PIR sensors. */
    @Column(name = "gym_count")
    @JsonProperty("gym_count")
    private int currentOccupancy;
}
