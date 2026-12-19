package tn.projet.spring.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.projet.spring.entity.Terrain;
import tn.projet.spring.service.GymnasiumService;
import tn.projet.spring.service.TerrainService;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/terrains")
@RequiredArgsConstructor
public class TerrainController {

    private final TerrainService terrainService;
    private final GymnasiumService gymnasiumService;

    @Value("${app.iot.device-key}")
    private String deviceKey;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Terrain createTerrain(@Valid @RequestBody Terrain terrain) {
        return terrainService.createTerrain(terrain);
    }

    @GetMapping
    public List<Terrain> getAllTerrains() {
        return terrainService.getAllTerrains();
    }

    @GetMapping("/{id}")
    public Terrain getTerrainById(@PathVariable Long id) {
        return terrainService.getTerrainById(id);
    }

    @PutMapping("/{id}")
    public Terrain updateTerrain(@PathVariable Long id, @Valid @RequestBody Terrain terrain) {
        return terrainService.updateTerrain(id, terrain);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTerrain(@PathVariable Long id) {
        terrainService.deleteTerrain(id);
    }

    /**
     * Called by the ESP32 occupancy sensor (see /iot). Authenticated with a shared device key
     * sent in the X-Device-Key header instead of a user JWT.
     */
    @PostMapping("/updateSensorData/{id}")
    public ResponseEntity<String> updateSensorData(@PathVariable Long id,
                                                   @RequestHeader(value = "X-Device-Key", required = false) String key,
                                                   @RequestParam("terrain_count") int terrainCount,
                                                   @RequestParam int soilMoisture,
                                                   @RequestParam("gym_count") int gymCount) {
        if (!isValidDeviceKey(key)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Clé de l'appareil invalide");
        }
        if (terrainCount < 0 || gymCount < 0 || soilMoisture < 0 || soilMoisture > 100) {
            throw new IllegalArgumentException("Valeurs de capteur hors limites");
        }

        terrainService.updateSensorData(id, terrainCount, soilMoisture);
        gymnasiumService.updateSensorDataIfPresent(id, gymCount);
        return ResponseEntity.ok("Données du capteur mises à jour avec succès");
    }

    @GetMapping("/getSensorData/{id}")
    public String getSensorData(@PathVariable Long id) {
        return terrainService.getSensorData(id);
    }

    /** Constant-time comparison to avoid leaking the key through response timing. */
    private boolean isValidDeviceKey(String key) {
        return key != null && MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8), deviceKey.getBytes(StandardCharsets.UTF_8));
    }
}
