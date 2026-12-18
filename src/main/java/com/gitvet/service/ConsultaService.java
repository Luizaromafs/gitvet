package com.gitvet.service;

import com.gitvet.model.Animal;
import com.gitvet.model.Consulta;
import com.gitvet.model.LogConsulta;
import com.gitvet.model.Servico;
import com.gitvet.model.Veterinario;
import com.gitvet.repository.AnimalRepository;
import com.gitvet.repository.ConsultaRepository;
import com.gitvet.repository.LogConsultaRepository;
import com.gitvet.repository.TutorRepository;
import com.gitvet.repository.VeterinarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AnimalService animalService;
    private final VeterinarioService veterinarioService;
    private final ServicoService servicoService;
    private final LogConsultaRepository logConsultaRepository;
    private final TutorRepository tutorRepository;
    private final AnimalRepository animalRepository;
    private final VeterinarioRepository veterinarioRepository;
    private final boolean appAuditEnabled;

    public ConsultaService(ConsultaRepository consultaRepository,
                           AnimalService animalService,
                           VeterinarioService veterinarioService,
                           ServicoService servicoService,
                           LogConsultaRepository logConsultaRepository,
                           TutorRepository tutorRepository,
                           AnimalRepository animalRepository,
                           VeterinarioRepository veterinarioRepository,
                           @Value("${gitvet.audit.app-enabled:true}") boolean appAuditEnabled) {
        this.consultaRepository = consultaRepository;
        this.animalService = animalService;
        this.veterinarioService = veterinarioService;
        this.servicoService = servicoService;
        this.logConsultaRepository = logConsultaRepository;
        this.tutorRepository = tutorRepository;
        this.animalRepository = animalRepository;
        this.veterinarioRepository = veterinarioRepository;
        this.appAuditEnabled = appAuditEnabled;
    }

    @Transactional
    public Consulta agendar(LocalDateTime dataConsulta, String observacoes,
                            Integer idAnimal, Integer idVeterinario, List<Integer> idsServicos) {
        if (dataConsulta == null) {
            throw new IllegalArgumentException("Data e hora da consulta sao obrigatorias.");
        }
        Animal animal = animalService.buscarPorId(idAnimal);
        Veterinario veterinario = veterinarioService.buscarPorId(idVeterinario);

        Consulta consulta = new Consulta(dataConsulta, normalizarOpcional(observacoes), animal, veterinario);
        Set<Servico> servicos = resolverServicos(idsServicos);
        consulta.setServicos(servicos);
        consulta.recalcularValorTotal();

        return consultaRepository.save(consulta);
    }

    public List<Consulta> listarTodas() {
        return consultaRepository.findAllByOrderByDataConsultaDesc();
    }

    public Consulta buscarPorId(Integer id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Consulta nao encontrada para o ID: " + id));
    }

    /**
     * Equivalente em Java a stored procedure T-SQL dbo.sp_HistoricoAnimal.
     */
    public List<Consulta> historicoPorAnimal(Integer idAnimal) {
        animalService.buscarPorId(idAnimal);
        return consultaRepository.findByAnimalIdAnimalOrderByDataConsultaDesc(idAnimal);
    }

    @Transactional
    public Consulta atualizar(Integer id, LocalDateTime novaData, String novasObservacoes,
                              Integer novoIdVeterinario, List<Integer> novosIdsServicos) {
        Consulta consulta = buscarPorId(id);
        BigDecimal valorAnterior = consulta.getValorTotal() == null ? BigDecimal.ZERO : consulta.getValorTotal();

        if (novaData != null) {
            consulta.setDataConsulta(novaData);
        }
        if (novasObservacoes != null && !novasObservacoes.isBlank()) {
            consulta.setObservacoes(novasObservacoes.trim());
        }
        if (novoIdVeterinario != null) {
            consulta.setVeterinario(veterinarioService.buscarPorId(novoIdVeterinario));
        }
        if (novosIdsServicos != null) {
            consulta.setServicos(resolverServicos(novosIdsServicos));
            consulta.recalcularValorTotal();
        }

        Consulta salva = consultaRepository.save(consulta);

        if (appAuditEnabled) {
            BigDecimal novoValor = salva.getValorTotal() == null ? BigDecimal.ZERO : salva.getValorTotal();
            String desc = String.format(
                    "Consulta ID %d atualizada. Valor: R$ %s -> R$ %s",
                    salva.getIdConsulta(),
                    valorAnterior.setScale(2, RoundingMode.HALF_UP),
                    novoValor.setScale(2, RoundingMode.HALF_UP)
            );
            logConsultaRepository.save(new LogConsulta(LocalDateTime.now(), desc));
        }

        return salva;
    }

    @Transactional
    public void excluir(Integer id) {
        Consulta consulta = buscarPorId(id);
        consultaRepository.delete(consulta);
    }

    public List<LogConsulta> listarLogs() {
        return logConsultaRepository.findAllByOrderByDataLogDesc();
    }

    public RelatorioClinica gerarRelatorio() {
        Double mediaRaw = consultaRepository.mediaValoresConsultas();
        BigDecimal media = BigDecimal.valueOf(mediaRaw == null ? 0.0 : mediaRaw)
                .setScale(2, RoundingMode.HALF_UP);

        return new RelatorioClinica(
                tutorRepository.count(),
                animalRepository.count(),
                veterinarioRepository.count(),
                consultaRepository.contarConsultas(),
                consultaRepository.somarValoresConsultas().setScale(2, RoundingMode.HALF_UP),
                media,
                consultaRepository.maiorValorConsulta().setScale(2, RoundingMode.HALF_UP),
                consultaRepository.menorValorConsulta().setScale(2, RoundingMode.HALF_UP)
        );
    }

    private Set<Servico> resolverServicos(List<Integer> idsServicos) {
        Set<Servico> servicos = new LinkedHashSet<>();
        if (idsServicos == null) {
            return servicos;
        }
        for (Integer idServico : idsServicos) {
            if (idServico != null) {
                servicos.add(servicoService.buscarPorId(idServico));
            }
        }
        return servicos;
    }

    private String normalizarOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
