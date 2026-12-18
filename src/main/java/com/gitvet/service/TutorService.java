package com.gitvet.service;

import com.gitvet.model.Tutor;
import com.gitvet.repository.TutorRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    @Transactional
    public Tutor cadastrar(String nome, String cpf, String telefone, String email) {
        String nomeLimpo = exigirTexto(nome, "Nome do tutor e obrigatorio.");
        String cpfLimpo = exigirTexto(cpf, "CPF do tutor e obrigatorio.");
        String emailLimpo = normalizarOpcional(email);
        String telefoneLimpo = normalizarOpcional(telefone);

        if (cpfLimpo.length() > 14) {
            throw new IllegalArgumentException("CPF deve ter no maximo 14 caracteres.");
        }
        if (tutorRepository.existsByCpf(cpfLimpo)) {
            throw new IllegalArgumentException("Ja existe um tutor cadastrado com este CPF.");
        }
        if (emailLimpo != null && tutorRepository.existsByEmailIgnoreCase(emailLimpo)) {
            throw new IllegalArgumentException("Ja existe um tutor cadastrado com este e-mail.");
        }

        return tutorRepository.save(new Tutor(nomeLimpo, cpfLimpo, telefoneLimpo, emailLimpo));
    }

    public List<Tutor> listarTodos() {
        return tutorRepository.findAll();
    }

    public Tutor buscarPorId(Integer id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tutor nao encontrado para o ID: " + id));
    }

    @Transactional
    public Tutor atualizar(Integer id, String nome, String cpf, String telefone, String email) {
        Tutor tutor = buscarPorId(id);

        if (nome != null && !nome.isBlank()) {
            tutor.setNome(nome.trim());
        }
        if (cpf != null && !cpf.isBlank()) {
            String novoCpf = cpf.trim();
            if (novoCpf.length() > 14) {
                throw new IllegalArgumentException("CPF deve ter no maximo 14 caracteres.");
            }
            tutorRepository.findByCpf(novoCpf)
                    .filter(existente -> !existente.getIdTutor().equals(id))
                    .ifPresent(existente -> {
                        throw new IllegalArgumentException("Outro tutor ja utiliza este CPF.");
                    });
            tutor.setCpf(novoCpf);
        }
        if (telefone != null && !telefone.isBlank()) {
            tutor.setTelefone(telefone.trim());
        }
        if (email != null && !email.isBlank()) {
            String novoEmail = email.trim();
            tutorRepository.findByEmailIgnoreCase(novoEmail)
                    .filter(existente -> !existente.getIdTutor().equals(id))
                    .ifPresent(existente -> {
                        throw new IllegalArgumentException("Outro tutor ja utiliza este e-mail.");
                    });
            tutor.setEmail(novoEmail);
        }

        return tutorRepository.save(tutor);
    }

    @Transactional
    public void excluir(Integer id) {
        Tutor tutor = buscarPorId(id);
        tutorRepository.delete(tutor);
    }

    private String exigirTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor.trim();
    }

    private String normalizarOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
