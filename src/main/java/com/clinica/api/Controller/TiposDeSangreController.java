package com.clinica.api.Controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.clinica.api.Models.TiposDeSangreModel;
import com.clinica.api.Repository.TiposDeSangreRepository;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tiposdesangre")
@RequiredArgsConstructor
public class TiposDeSangreController {
    private final TiposDeSangreRepository tiposDeSangreRepository;

    @GetMapping
    public ResponseEntity<List<TiposDeSangreModel>> listarTiposDeSangre() {
        return ResponseEntity.ok(tiposDeSangreRepository.findAll());
    }
}