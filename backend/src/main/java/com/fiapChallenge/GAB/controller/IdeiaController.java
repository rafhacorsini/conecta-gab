package com.fiapChallenge.GAB.controller;

import com.fiapChallenge.GAB.dto.IdeiaExibirDTO;
import com.fiapChallenge.GAB.model.Ideia;
import com.fiapChallenge.GAB.service.IdeiaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class IdeiaController {

    @Autowired
    private IdeiaService ideiaService;

    @PostMapping("/ideia")
    public ResponseEntity<Ideia> salvar(@RequestBody Ideia ideia) {
        Ideia ideiaSalva = ideiaService.salvar(ideia);
        return ResponseEntity.status(HttpStatus.CREATED).body(ideiaSalva);
    }

    @GetMapping("/ideia")
    @ResponseStatus(HttpStatus.OK)
    public List<IdeiaExibirDTO> listarTodas() {
        return ideiaService.listarTodas();
    }

    @GetMapping("/ideia/{id}")
    public ResponseEntity<IdeiaExibirDTO> buscarPorId(@PathVariable Long id) {
        try {
            IdeiaExibirDTO dto = ideiaService.buscarPorId(id).get();
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/ideia/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        ideiaService.excluir(id);
    }


    @PutMapping("/ideia")
    @ResponseStatus(HttpStatus.OK)
    public Ideia atualizar(@RequestBody Ideia ideia) {
        return ideiaService.atualizar(ideia);
    }
}