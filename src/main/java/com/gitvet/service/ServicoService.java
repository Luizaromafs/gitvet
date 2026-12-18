package com.gitvet.service;

import com.gitvet.model.Servico;
import com.gitvet.repository.ServicoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicoService {

    private final ServicoRepository servicoRepository;

    public ServicoService(ServicoRepository servicoRepository) {
        this.servicoRepository = servicoRepository;
    }

    @Transactional
    public Servico cadastrar(String descricao, BigDecimal valor) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descricao do servico e obrigatoria.");
        }
        validarValor(valor);
        return servicoRepository.save(new Servico(descricao.trim(), valor));
    }

    public List<Servico> listarTodos() {
        return servicoRepository.findAll();
    }

    public Servico buscarPorId(Integer id) {
        return servicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Servico nao encontrado para o ID: " + id));
    }

    @Transactional
    public Servico atualizar(Integer id, String descricao, BigDecimal valor) {
        Servico servico = buscarPorId(id);
        if (descricao != null && !descricao.isBlank()) {
            servico.setDescricao(descricao.trim());
        }
        if (valor != null) {
            validarValor(valor);
            servico.setValor(valor);
        }
        return servicoRepository.save(servico);
    }

    @Transactional
    public void excluir(Integer id) {
        Servico servico = buscarPorId(id);
        servicoRepository.delete(servico);
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Valor do servico deve ser igual ou maior que zero.");
        }
    }
}
