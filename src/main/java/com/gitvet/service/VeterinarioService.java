package com.gitvet.service;

import com.gitvet.model.Veterinario;
import com.gitvet.repository.ConsultaRepository;
import com.gitvet.repository.VeterinarioRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;
    private final ConsultaRepository consultaRepository;

    public VeterinarioService(VeterinarioRepository veterinarioRepository,
                              ConsultaRepository consultaRepository) {
        this.veterinarioRepository = veterinarioRepository;
        this.consultaRepository = consultaRepository;
    }

    @Transactional
    public Veterinario cadastrar(String nome, String crmv, String especialidade) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do veterinario e obrigatorio.");
        }
        if (crmv == null || crmv.isBlank()) {
            throw new IllegalArgumentException("CRMV e obrigatorio.");
        }
        String crmvLimpo = crmv.trim().toUpperCase();
        if (veterinarioRepository.existsByCrmvIgnoreCase(crmvLimpo)) {
            throw new IllegalArgumentException("Ja existe um veterinario cadastrado com este CRMV.");
        }
        String espLimpa = (especialidade == null || especialidade.isBlank()) ? null : especialidade.trim();
        return veterinarioRepository.save(new Veterinario(nome.trim(), crmvLimpo, espLimpa));
    }

    public List<Veterinario> listarTodos() {
        return veterinarioRepository.findAll();
    }

    public Veterinario buscarPorId(Integer id) {
        return veterinarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Veterinario nao encontrado para o ID: " + id));
    }

    @Transactional
    public Veterinario atualizar(Integer id, String nome, String crmv, String especialidade) {
        Veterinario vet = buscarPorId(id);

        if (nome != null && !nome.isBlank()) {
            vet.setNome(nome.trim());
        }
        if (crmv != null && !crmv.isBlank()) {
            String novoCrmv = crmv.trim().toUpperCase();
            veterinarioRepository.findByCrmvIgnoreCase(novoCrmv)
                    .filter(existente -> !existente.getIdVeterinario().equals(id))
                    .ifPresent(existente -> {
                        throw new IllegalArgumentException("Outro veterinario ja possui este CRMV.");
                    });
            vet.setCrmv(novoCrmv);
        }
        if (especialidade != null && !especialidade.isBlank()) {
            vet.setEspecialidade(especialidade.trim());
        }

        return veterinarioRepository.save(vet);
    }

    @Transactional
    public void excluir(Integer id) {
        Veterinario vet = buscarPorId(id);
        if (consultaRepository.existsByVeterinarioIdVeterinario(id)) {
            throw new IllegalStateException("Nao e possivel excluir veterinario com consultas vinculadas.");
        }
        veterinarioRepository.delete(vet);
    }
}
