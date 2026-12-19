package tn.projet.spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.projet.spring.entity.Gymnasium;
import tn.projet.spring.exception.ResourceNotFoundException;
import tn.projet.spring.repository.GymnasiumRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GymnasiumService {

    private final GymnasiumRepository gymnasiumRepository;

    public Gymnasium createGymnasium(Gymnasium gymnasium) {
        gymnasium.setId(null);
        return gymnasiumRepository.save(gymnasium);
    }

    public List<Gymnasium> getAllGymnasiums() {
        return gymnasiumRepository.findAll();
    }

    public Gymnasium getGymnasiumById(Long id) {
        return gymnasiumRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Gymnase", id));
    }

    @Transactional
    public Gymnasium updateGymnasium(Long id, Gymnasium changes) {
        Gymnasium gymnasium = getGymnasiumById(id);
        gymnasium.setName(changes.getName());
        gymnasium.setLocation(changes.getLocation());
        gymnasium.setCapacity(changes.getCapacity());
        gymnasium.setType(changes.getType());
        return gymnasiumRepository.save(gymnasium);
    }

    /**
     * Stores the live occupancy pushed by the sensors, if a gym is linked to this sensor id.
     * The configured capacity is never overwritten.
     */
    @Transactional
    public void updateSensorDataIfPresent(Long id, int currentOccupancy) {
        gymnasiumRepository.findById(id).ifPresent(gymnasium -> {
            gymnasium.setCurrentOccupancy(currentOccupancy);
            gymnasiumRepository.save(gymnasium);
        });
    }

    public void deleteGymnasium(Long id) {
        gymnasiumRepository.delete(getGymnasiumById(id));
    }

    public String getSensorData(Long id) {
        Gymnasium gymnasium = getGymnasiumById(id);
        return "Gymnasium: " + gymnasium.getName()
                + ", Occupancy: " + gymnasium.getCurrentOccupancy() + "/" + gymnasium.getCapacity();
    }
}
