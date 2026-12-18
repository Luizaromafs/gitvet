package com.gitvet.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gitvet.model.Animal;
import com.gitvet.model.Consulta;
import com.gitvet.model.LogConsulta;
import com.gitvet.model.Servico;
import com.gitvet.model.Tutor;
import com.gitvet.model.Veterinario;
import com.gitvet.repository.AnimalRepository;
import com.gitvet.repository.ConsultaRepository;
import com.gitvet.repository.LogConsultaRepository;
import com.gitvet.repository.TutorRepository;
import com.gitvet.repository.VeterinarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GitVetServiceTest {

    @Mock
    private TutorRepository tutorRepository;
    @Mock
    private AnimalRepository animalRepository;
    @Mock
    private VeterinarioRepository veterinarioRepository;
    @Mock
    private ConsultaRepository consultaRepository;
    @Mock
    private LogConsultaRepository logConsultaRepository;
    @Mock
    private ServicoService servicoService;

    private TutorService tutorService;
    private AnimalService animalService;
    private VeterinarioService veterinarioService;
    private ConsultaService consultaService;

    @BeforeEach
    void setUp() {
        tutorService = new TutorService(tutorRepository);
        animalService = new AnimalService(animalRepository, tutorService);
        veterinarioService = new VeterinarioService(veterinarioRepository, consultaRepository);
        consultaService = new ConsultaService(
                consultaRepository, animalService, veterinarioService, servicoService,
                logConsultaRepository, tutorRepository, animalRepository, veterinarioRepository, true
        );
    }

    @Test
    void deveImpedirCadastroDeTutorComCpfDuplicado() {
        when(tutorRepository.existsByCpf("111.222.333-44")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                tutorService.cadastrar("Maria", "111.222.333-44", null, "maria@exemplo.com"));
    }

    @Test
    void deveRejeitarAnimalComSexoInvalidoOuPesoNaoPositivo() {
        assertThrows(IllegalArgumentException.class, () ->
                animalService.cadastrar("Bolt", "Cao", "SRD", "X", LocalDate.of(2022, 1, 1), new BigDecimal("5"), 1));

        assertThrows(IllegalArgumentException.class, () ->
                animalService.cadastrar("Bolt", "Cao", "SRD", "M", LocalDate.of(2022, 1, 1), BigDecimal.ZERO, 1));
    }

    @Test
    void deveCalcularIdadeDoAnimalCorretamente() {
        Animal animal = new Animal();
        animal.setDataNascimento(LocalDate.now().minusYears(3).minusDays(1));
        assertEquals(3, animal.calcularIdade());
    }

    @Test
    void deveAgendarConsultaCalculandoValorTotalDosServicos() {
        Tutor tutor = new Tutor("Ana", "111.222.333-44", null, null);
        tutor.setIdTutor(1);

        Animal animal = new Animal("Thor", "Cao", "Golden", "M", LocalDate.of(2022, 5, 1), new BigDecimal("28.0"), tutor);
        animal.setIdAnimal(1000);

        Veterinario vet = new Veterinario("Dra. Beatriz", "CRMV-PE 1024", "Clinica Geral");
        vet.setIdVeterinario(1);

        Servico s1 = new Servico("Consulta", new BigDecimal("120.00"));
        s1.setIdServico(1);
        Servico s2 = new Servico("Vacina", new BigDecimal("95.00"));
        s2.setIdServico(2);

        when(animalRepository.findById(1000)).thenReturn(Optional.of(animal));
        when(veterinarioRepository.findById(1)).thenReturn(Optional.of(vet));
        when(servicoService.buscarPorId(1)).thenReturn(s1);
        when(servicoService.buscarPorId(2)).thenReturn(s2);
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(inv -> inv.getArgument(0));

        Consulta resultado = consultaService.agendar(
                LocalDateTime.of(2026, 6, 20, 10, 0),
                "Revisao geral",
                1000,
                1,
                List.of(1, 2)
        );

        assertEquals(new BigDecimal("215.00"), resultado.getValorTotal());
        assertEquals(2, resultado.getServicos().size());
    }

    @Test
    void deveRegistrarLogAoAtualizarConsultaQuandoAuditoriaAppAtiva() {
        Consulta existente = new Consulta();
        existente.setIdConsulta(10);
        existente.setValorTotal(new BigDecimal("120.00"));
        existente.setDataConsulta(LocalDateTime.of(2026, 6, 20, 10, 0));

        when(consultaRepository.findById(10)).thenReturn(Optional.of(existente));
        when(consultaRepository.save(any(Consulta.class))).thenAnswer(inv -> inv.getArgument(0));

        consultaService.atualizar(10, null, "Retorno confirmado", null, null);

        verify(logConsultaRepository).save(any(LogConsulta.class));
    }
}
