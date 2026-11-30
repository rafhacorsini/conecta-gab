package com.fiapChallenge.GAB.service;

import com.fiapChallenge.GAB.dto.IdeiaExibirDTO;
import com.fiapChallenge.GAB.model.Diretriz;
import com.fiapChallenge.GAB.model.Ideia;
import com.fiapChallenge.GAB.model.Usuario;
import com.fiapChallenge.GAB.repository.DiretrizRepository;
import com.fiapChallenge.GAB.repository.IdeiaRepository;
import com.fiapChallenge.GAB.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class IdeiaService {

    @Autowired
    private IdeiaRepository ideiaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DiretrizRepository diretrizRepository;



    // Salvar uma nova ideia
    public Ideia salvar(Ideia ideia) {

        Usuario usuario = usuarioRepository.findById(ideia.getUsuario().getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        // buscando uma diretriz para a ideia criada
        Diretriz diretriz = diretrizRepository.findById(ideia.getDiretriz().getDiretrizId())
                .orElseThrow(() -> new RuntimeException("Diretriz não encontrada!"));


        ideia.setUsuario(usuario);
        ideia.setDiretriz(diretriz);
        return ideiaRepository.save(ideia);
    }



    // Listar todas as ideias transformando em DTO
    public List<IdeiaExibirDTO> listarTodas() {
        return ideiaRepository.findAll()
                .stream()
                .map(IdeiaExibirDTO::new)
                .toList();
    }



    // Buscar por ID
    public Optional<IdeiaExibirDTO> buscarPorId(Long id) {
        return ideiaRepository.findById(id)
                .map(IdeiaExibirDTO::new);
    }


    // Excluir ideia
    public void excluir(Long id) {
        ideiaRepository.deleteById(id);
    }



    // Atualizar ideia
    public Ideia atualizar(Ideia ideia) {
        return ideiaRepository.save(ideia);
    }
}