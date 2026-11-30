package com.fiapChallenge.GAB.service;


import com.fiapChallenge.GAB.dto.UsuarioExibirDTO;
import com.fiapChallenge.GAB.model.Usuario;
import com.fiapChallenge.GAB.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;


// Salva um novo usuario

    public Usuario salvarUsuario(Usuario usuario){
    return usuarioRepository.save(usuario);

}

//listando todos os usuarios

    public List<UsuarioExibirDTO> listarTodos(){
        return usuarioRepository
                .findAll()
                .stream()
                .map(UsuarioExibirDTO:: new)
                .toList();
    }


    //buscando por id um usuario especifico
    public Optional<UsuarioExibirDTO> buscarPorId(Long id) {
        return usuarioRepository.findById(id).map(UsuarioExibirDTO::new);
    }


// excluindo usuario pelo id

    public void excluir(Long id){
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);
        if (usuarioOptional.isPresent()){
            usuarioRepository.delete(usuarioOptional.get());
        }else {
            throw new RuntimeException("Usuario não encontrado!");
        }
    }


//atualizando um usuario

    public Usuario atualizar ( Usuario usuario) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(usuario.getUsuarioId());

        if(usuarioOptional.isPresent()){
            return usuarioRepository.save(usuario);
        }else {
            throw new RuntimeException("Usuario não encontrado!");

        }
    }




}// fecha public class
