package com.fiapChallenge.GAB.controller;


import com.fiapChallenge.GAB.dto.UsuarioExibirDTO;
import com.fiapChallenge.GAB.model.Usuario;
import com.fiapChallenge.GAB.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    //criar um novo usuairo
    @PostMapping("/usuario")
    public ResponseEntity<Usuario> salvar(@RequestBody Usuario usuario) {
        Usuario usuarioSalvo = usuarioService.salvarUsuario(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioSalvo);
    }


    // exibir usuarios por lista
    @GetMapping("/usuario")
    @ResponseStatus(HttpStatus.OK)
    public List<UsuarioExibirDTO> listarPorId() {
        return usuarioService.listarTodos();
    }


    @GetMapping("/usuario/{id}")
    public ResponseEntity<UsuarioExibirDTO> buscarPorId(@PathVariable Long id) { // <-- Sem ponto e vírgula aqui!
        try {
            UsuarioExibirDTO usuarioDTO = usuarioService.buscarPorId(id).get();
            return ResponseEntity.ok(usuarioDTO);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/usuario/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
    }

    // atualizando um cadastro
    @PutMapping("/usuario/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Usuario atualizar(@PathVariable Long id, @RequestBody Usuario usuario) {
        usuario.setUsuarioId(id);
        return usuarioService.atualizar(usuario);
    }
}



