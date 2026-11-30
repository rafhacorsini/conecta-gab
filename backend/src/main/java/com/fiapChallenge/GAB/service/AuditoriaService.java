package com.fiapChallenge.GAB.service;

import com.fiapChallenge.GAB.model.Auditoria;
import com.fiapChallenge.GAB.model.Ideia;
import com.fiapChallenge.GAB.model.Usuario;
import com.fiapChallenge.GAB.repository.AuditoriaRepository;
import com.fiapChallenge.GAB.repository.IdeiaRepository;
import com.fiapChallenge.GAB.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AuditoriaService {

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private IdeiaRepository ideiaRepository;

    // Registrar um novo log de auditoria
    public Auditoria registrarLog(Auditoria auditoria) {
        Usuario usuario = usuarioRepository.findById(auditoria.getUsuario().getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuário do log não encontrado!"));

        Ideia ideia = ideiaRepository.findById(auditoria.getIdeia().getIdIdeia())
                .orElseThrow(() -> new RuntimeException("Ideia do log não encontrada!"));

        auditoria.setUsuario(usuario);
        auditoria.setIdeia(ideia);

        // Garante que o log seja gravado com a data atual do sistema se o front não enviar
        if (auditoria.getDataHora() == null) {
            auditoria.setDataHora(LocalDate.now());
        }

        return auditoriaRepository.save(auditoria);
    }

    public List<Auditoria> listarTodosLogs() {
        return auditoriaRepository.findAll();
    }

    public Optional<Auditoria> buscarPorId(Long id) {
        return auditoriaRepository.findById(id);
    }
}