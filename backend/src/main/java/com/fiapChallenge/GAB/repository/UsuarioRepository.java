package com.fiapChallenge.GAB.repository;

import com.fiapChallenge.GAB.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
