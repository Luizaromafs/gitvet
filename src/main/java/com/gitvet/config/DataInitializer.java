package com.gitvet.config;

import com.gitvet.model.Animal;
import com.gitvet.model.Consulta;
import com.gitvet.model.LogConsulta;
import com.gitvet.model.Servico;
import com.gitvet.model.Tutor;
import com.gitvet.model.Veterinario;
import com.gitvet.repository.AnimalRepository;
import com.gitvet.repository.ConsultaRepository;
import com.gitvet.repository.LogConsultaRepository;
import com.gitvet.repository.ServicoRepository;
import com.gitvet.repository.TutorRepository;
import com.gitvet.repository.VeterinarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Popula dados ficticios automaticamente apenas no perfil 'h2' para facilitar testes locais.
 */
@Configuration
@Profile("h2")
public class DataInitializer {

    @Bean
    CommandLineRunner popularDadosDemo(TutorRepository tutorRepo,
                                       AnimalRepository animalRepo,
                                       VeterinarioRepository vetRepo,
                                       ServicoRepository servicoRepo,
                                       ConsultaRepository consultaRepo,
                                       LogConsultaRepository logRepo) {
        return args -> {
            if (tutorRepo.count() > 0) {
                return;
            }

            Tutor t1 = tutorRepo.save(new Tutor("Ana Clara Mendes", "111.222.333-44", "(81) 99100-1001", "ana.mendes@exemplo.com"));
            Tutor t2 = tutorRepo.save(new Tutor("Lucas Oliveira", "222.333.444-55", "(81) 99200-2002", "lucas.oliveira@exemplo.com"));
            Tutor t3 = tutorRepo.save(new Tutor("Camila Ferreira", "333.444.555-66", "(81) 99300-3003", "camila.ferreira@exemplo.com"));

            Animal a1 = animalRepo.save(new Animal("Thor", "Cao", "Golden Retriever", "M", LocalDate.of(2022, 4, 15), new BigDecimal("29.50"), t1));
            Animal a2 = animalRepo.save(new Animal("Luna", "Gato", "Siames", "F", LocalDate.of(2023, 8, 10), new BigDecimal("4.20"), t2));
            Animal a3 = animalRepo.save(new Animal("Pipoca", "Cao", "SRD", "F", LocalDate.of(2021, 1, 20), new BigDecimal("11.80"), t3));

            Veterinario v1 = vetRepo.save(new Veterinario("Dra. Beatriz Silva", "CRMV-PE 1024", "Clinica Geral"));
            Veterinario v2 = vetRepo.save(new Veterinario("Dr. Rafael Costa", "CRMV-PE 2048", "Dermatologia"));
            Veterinario v3 = vetRepo.save(new Veterinario("Dra. Fernanda Lima", "CRMV-PE 3072", "Cirurgia"));

            Servico s1 = servicoRepo.save(new Servico("Consulta Clinica", new BigDecimal("120.00")));
            Servico s2 = servicoRepo.save(new Servico("Vacina V10", new BigDecimal("95.00")));
            Servico s3 = servicoRepo.save(new Servico("Exame de Sangue", new BigDecimal("150.00")));

            Consulta c1 = new Consulta(LocalDateTime.of(2026, 6, 10, 9, 30), "Check-up anual e reforco vacinal.", a1, v1);
            c1.setServicos(Set.of(s1, s2));
            c1.recalcularValorTotal();
            c1 = consultaRepo.save(c1);

            Consulta c2 = new Consulta(LocalDateTime.of(2026, 6, 12, 14, 0), "Avaliacao dermatologica leve.", a2, v2);
            c2.setServicos(Set.of(s1, s3));
            c2.recalcularValorTotal();
            c2 = consultaRepo.save(c2);

            Consulta c3 = new Consulta(LocalDateTime.of(2026, 6, 15, 16, 15), "Retorno pos-exames.", a3, v3);
            c3.setServicos(Set.of(s1));
            c3.recalcularValorTotal();
            c3 = consultaRepo.save(c3);

            logRepo.save(new LogConsulta(LocalDateTime.now(), "Carga inicial: consulta ID " + c1.getIdConsulta() + " registrada."));
            logRepo.save(new LogConsulta(LocalDateTime.now(), "Carga inicial: consulta ID " + c2.getIdConsulta() + " registrada."));
            logRepo.save(new LogConsulta(LocalDateTime.now(), "Carga inicial: consulta ID " + c3.getIdConsulta() + " registrada."));
        };
    }
}
