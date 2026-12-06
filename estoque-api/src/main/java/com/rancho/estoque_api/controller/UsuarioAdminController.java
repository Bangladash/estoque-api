package com.rancho.estoque_api.controller;

import com.rancho.estoque_api.dto.RegisterDTO;
import com.rancho.estoque_api.dto.ResetSenhaDTO;
import com.rancho.estoque_api.dto.UsuarioResumoDTO;
import com.rancho.estoque_api.model.Usuario;
import com.rancho.estoque_api.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioAdminController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminController(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResumoDTO>> listar() {
        List<UsuarioResumoDTO> lista = usuarioRepository.findAll().stream()
                .map(u -> new UsuarioResumoDTO(u.getId(), u.getNomeGuerra(), u.getRole()))
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody @Valid RegisterDTO dto) {
        if (usuarioRepository.findByNomeGuerra(dto.nomeGuerra()).isPresent()) {
            return ResponseEntity.badRequest().body("Nome de guerra já cadastrado.");
        }
        Usuario novo = new Usuario();
        novo.setNomeGuerra(dto.nomeGuerra());
        novo.setSenha(passwordEncoder.encode(dto.senha()));
        novo.setRole(dto.role());
        usuarioRepository.save(novo);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UsuarioResumoDTO(novo.getId(), novo.getNomeGuerra(), novo.getRole()));
    }

    @PutMapping("/{id}/senha")
    public ResponseEntity<?> alterarSenha(@PathVariable Long id, @RequestBody @Valid ResetSenhaDTO dto) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));
        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Senha atualizada.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> apagar(@PathVariable Long id, Authentication auth) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        if (auth != null && auth.getName().equals(usuario.getNomeGuerra())) {
            return ResponseEntity.badRequest().body("Não é permitido apagar o próprio usuário logado.");
        }

        usuarioRepository.delete(usuario);
        return ResponseEntity.noContent().build();
    }
}