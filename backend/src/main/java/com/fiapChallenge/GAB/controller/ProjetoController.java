package com.fiapChallenge.GAB.controller;

import com.fiapChallenge.GAB.model.Projeto;
import com.fiapChallenge.GAB.service.ProjetoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ProjetoController {

    @Autowired
    private ProjetoService projetoService;

    @PostMapping("/projeto")
    public ResponseEntity<Projeto> salvar(@RequestBody Projeto projeto) {
        Projeto projetoSalvo = projetoService.salvar(projeto);
        return ResponseEntity.status(HttpStatus.CREATED).body(projetoSalvo);
    }

    @GetMapping("/projeto")
    @ResponseStatus(HttpStatus.OK)
    public List<Projeto> listarTodos() {
        return projetoService.listarTodos();
    }

    @GetMapping("/projeto/{id}")
    public ResponseEntity<Projeto> buscarPorId(@PathVariable Long id) {
        return projetoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/projeto/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        projetoService.excluir(id);
    }

    @PutMapping("/projeto")
    @ResponseStatus(HttpStatus.OK)
    public Projeto atualizar(@RequestBody Projeto projeto) {
        return projetoService.atualizar(projeto);
    }
}