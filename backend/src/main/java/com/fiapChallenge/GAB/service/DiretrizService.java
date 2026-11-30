package com.fiapChallenge.GAB.service;

import com.fiapChallenge.GAB.model.Diretriz;
import com.fiapChallenge.GAB.repository.DiretrizRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DiretrizService {

    @Autowired
    private DiretrizRepository diretrizRepository;

    public Diretriz salvar(Diretriz diretriz) {
        return diretrizRepository.save(diretriz);
    }

    public List<Diretriz> listarTodas() {
        return diretrizRepository.findAll();
    }

    public Optional<Diretriz> buscarPorId(Long id) {
        return diretrizRepository.findById(id);
    }

    public void excluir(Long id) {
        diretrizRepository.deleteById(id);
    }

    public Diretriz atualizar(Diretriz diretriz) {
        return diretrizRepository.save(diretriz);
    }
}