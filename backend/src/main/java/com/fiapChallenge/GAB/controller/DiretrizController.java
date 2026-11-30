package com.fiapChallenge.GAB.controller;

import com.fiapChallenge.GAB.model.Diretriz;
import com.fiapChallenge.GAB.service.DiretrizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DiretrizController {

    @Autowired
    private DiretrizService diretrizService;

    @PostMapping("/diretriz")
    public ResponseEntity<Diretriz> salvar(@RequestBody Diretriz diretriz) {
        Diretriz diretrizSalva = diretrizService.salvar(diretriz);
        return ResponseEntity.status(HttpStatus.CREATED).body(diretrizSalva);
    }

    @GetMapping("/diretriz")
    @ResponseStatus(HttpStatus.OK)
    public List<Diretriz> listarTodas() {
        return diretrizService.listarTodas();
    }

    @GetMapping("/diretriz/{id}")
    public ResponseEntity<Diretriz> buscarPorId(@PathVariable Long id) {
        return diretrizService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/diretriz/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        diretrizService.excluir(id);
    }

    @PutMapping("/diretriz")
    @ResponseStatus(HttpStatus.OK)
    public Diretriz atualizar(@RequestBody Diretriz diretriz) {
        return diretrizService.atualizar(diretriz);
    }
}