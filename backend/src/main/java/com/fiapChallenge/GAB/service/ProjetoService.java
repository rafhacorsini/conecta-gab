package com.fiapChallenge.GAB.service;

import com.fiapChallenge.GAB.model.Ideia;
import com.fiapChallenge.GAB.model.Projeto;
import com.fiapChallenge.GAB.model.Usuario;
import com.fiapChallenge.GAB.repository.IdeiaRepository;
import com.fiapChallenge.GAB.repository.ProjetoRepository;
import com.fiapChallenge.GAB.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjetoService {

    @Autowired
    private ProjetoRepository projetoRepository;

    @Autowired
    private IdeiaRepository ideiaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Salvar projeto validando a ideia e o usuario que deu a ideia
    public Projeto salvar(Projeto projeto) {
        Ideia ideia = ideiaRepository.findById(projeto.getIdeia().getIdIdeia())
                .orElseThrow(() -> new RuntimeException("Ideia não encontrada para vincular ao projeto!"));

        //validando quem teve a ideia
        Usuario gestor = usuarioRepository.findById(projeto.getGestor().getUsuarioId())
                        .orElseThrow(() -> new RuntimeException("Gestor não foi encontraddo"));



        projeto.setIdeia(ideia);
        projeto.setGestor(gestor);
    return projetoRepository.save(projeto);
    }

    public List<Projeto> listarTodos() {
        return projetoRepository.findAll();
    }

    public Optional<Projeto> buscarPorId(Long id) {
        return projetoRepository.findById(id);
    }

    public void excluir(Long id) {
        projetoRepository.deleteById(id);
    }

    public Projeto atualizar(Projeto projeto) {
        return projetoRepository.save(projeto);
    }
}