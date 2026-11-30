package com.fiapChallenge.GAB.controller;

import com.fiapChallenge.GAB.model.Auditoria;
import com.fiapChallenge.GAB.service.AuditoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@CrossOrigin(origins = "*")
public class AuditoriaController {

    @Autowired
    private AuditoriaService auditoriaService;

    @PostMapping
    public ResponseEntity<Auditoria> registrarLog(@RequestBody Auditoria auditoria) {
        Auditoria logSalvo = auditoriaService.registrarLog(auditoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(logSalvo);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<Auditoria> listarTodos() {
        return auditoriaService.listarTodosLogs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Auditoria> buscarPorId(@PathVariable Long id) {
        return auditoriaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}