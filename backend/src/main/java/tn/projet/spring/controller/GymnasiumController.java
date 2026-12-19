package tn.projet.spring.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.projet.spring.entity.Gymnasium;
import tn.projet.spring.service.GymnasiumService;

import java.util.List;

@RestController
@RequestMapping("/api/gymnasiums")
@RequiredArgsConstructor
public class GymnasiumController {

    private final GymnasiumService gymnasiumService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Gymnasium createGymnasium(@Valid @RequestBody Gymnasium gymnasium) {
        return gymnasiumService.createGymnasium(gymnasium);
    }

    @GetMapping
    public List<Gymnasium> getAllGymnasiums() {
        return gymnasiumService.getAllGymnasiums();
    }

    @GetMapping("/{id}")
    public Gymnasium getGymnasiumById(@PathVariable Long id) {
        return gymnasiumService.getGymnasiumById(id);
    }

    @PutMapping("/{id}")
    public Gymnasium updateGymnasium(@PathVariable Long id, @Valid @RequestBody Gymnasium gymnasium) {
        return gymnasiumService.updateGymnasium(id, gymnasium);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGymnasium(@PathVariable Long id) {
        gymnasiumService.deleteGymnasium(id);
    }

    @GetMapping("/getSensorData/{id}")
    public String getSensorData(@PathVariable Long id) {
        return gymnasiumService.getSensorData(id);
    }
}
