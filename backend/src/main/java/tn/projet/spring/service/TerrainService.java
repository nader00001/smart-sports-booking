package tn.projet.spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.projet.spring.entity.Terrain;
import tn.projet.spring.exception.ResourceNotFoundException;
import tn.projet.spring.repository.TerrainRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TerrainService {

    private final TerrainRepository terrainRepository;

    public Terrain createTerrain(Terrain terrain) {
        terrain.setId(null);
        return terrainRepository.save(terrain);
    }

    public List<Terrain> getAllTerrains() {
        return terrainRepository.findAll();
    }

    public Terrain getTerrainById(Long id) {
        return terrainRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Terrain", id));
    }

    @Transactional
    public Terrain updateTerrain(Long id, Terrain changes) {
        Terrain terrain = getTerrainById(id);
        terrain.setName(changes.getName());
        terrain.setLocation(changes.getLocation());
        terrain.setCapacity(changes.getCapacity());
        terrain.setType(changes.getType());
        return terrainRepository.save(terrain);
    }

    /** Stores the live values pushed by the sensors. The configured capacity is never overwritten. */
    @Transactional
    public Terrain updateSensorData(Long id, int currentOccupancy, int soilMoisture) {
        Terrain terrain = getTerrainById(id);
        terrain.setCurrentOccupancy(currentOccupancy);
        terrain.setSoilMoisture(soilMoisture);
        return terrainRepository.save(terrain);
    }

    public void deleteTerrain(Long id) {
        terrainRepository.delete(getTerrainById(id));
    }

    public String getSensorData(Long id) {
        Terrain terrain = getTerrainById(id);
        return "Terrain: " + terrain.getName()
                + ", Occupancy: " + terrain.getCurrentOccupancy() + "/" + terrain.getCapacity()
                + ", Soil Moisture: " + terrain.getSoilMoisture() + "%";
    }
}
