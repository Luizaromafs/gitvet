package com.gitvet;

import com.gitvet.cli.ConsoleTable;
import com.gitvet.model.Animal;
import com.gitvet.model.Consulta;
import com.gitvet.model.LogConsulta;
import com.gitvet.model.Servico;
import com.gitvet.model.Tutor;
import com.gitvet.model.Veterinario;
import com.gitvet.service.AnimalService;
import com.gitvet.service.ConsultaService;
import com.gitvet.service.RelatorioClinica;
import com.gitvet.service.ServicoService;
import com.gitvet.service.TutorService;
import com.gitvet.service.VeterinarioService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.stream.Collectors;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gitvet.cli.enabled", havingValue = "true", matchIfMissing = true)
public class MenuConsole {

    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ConfigurableApplicationContext context;
    private final TutorService tutorService;
    private final AnimalService animalService;
    private final VeterinarioService veterinarioService;
    private final ServicoService servicoService;
    private final ConsultaService consultaService;

    public MenuConsole(ConfigurableApplicationContext context,
                       TutorService tutorService,
                       AnimalService animalService,
                       VeterinarioService veterinarioService,
                       ServicoService servicoService,
                       ConsultaService consultaService) {
        this.context = context;
        this.tutorService = tutorService;
        this.animalService = animalService;
        this.veterinarioService = veterinarioService;
        this.servicoService = servicoService;
        this.consultaService = consultaService;
    }

    /**
     * Inicia a CLI em thread dedicada para nao bloquear a inicializacao do Spring Boot.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void iniciarAsync() {
        Thread cliThread = new Thread(this::executarLoopPrincipal, "gitvet-cli");
        cliThread.setDaemon(false);
        cliThread.start();
    }

    private void executarLoopPrincipal() {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean executando = true;
            while (executando) {
                System.out.println();
                System.out.println("====================================================");
                System.out.println("  GITVET - Sistema de Gestao para Clinicas Vet");
                System.out.println("====================================================");
                System.out.println("1. Tutores");
                System.out.println("2. Animais");
                System.out.println("3. Veterinarios");
                System.out.println("4. Servicos");
                System.out.println("5. Consultas");
                System.out.println("6. Historico do Animal e Relatorios");
                System.out.println("0. Sair");
                String opcao = lerLinha(scanner, "Escolha uma opcao: ");

                try {
                    switch (opcao) {
                        case "1" -> menuTutores(scanner);
                        case "2" -> menuAnimais(scanner);
                        case "3" -> menuVeterinarios(scanner);
                        case "4" -> menuServicos(scanner);
                        case "5" -> menuConsultas(scanner);
                        case "6" -> menuRelatorios(scanner);
                        case "0" -> {
                            System.out.println("Encerrando GitVet. Ate logo!");
                            executando = false;
                        }
                        default -> System.out.println("Opcao invalida.");
                    }
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    System.out.println("[ERRO] " + ex.getMessage());
                } catch (Exception ex) {
                    System.out.println("[ERRO INESPERADO] " + ex.getMessage());
                }
            }
        } catch (NoSuchElementException ignored) {
            // Entrada padrao encerrada (EOF)
        } finally {
            int exitCode = SpringApplication.exit(context, () -> 0);
            System.exit(exitCode);
        }
    }

    // ------------------------------------------------------------------ Tutores
    private void menuTutores(Scanner sc) {
        System.out.println("\n--- TUTORES ---");
        System.out.println("1. Incluir  2. Listar  3. Buscar por ID  4. Alterar  5. Excluir  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                String nome = lerLinha(sc, "Nome: ");
                String cpf = lerLinha(sc, "CPF (ex: 123.456.789-00): ");
                String telefone = lerLinha(sc, "Telefone (opcional): ");
                String email = lerLinha(sc, "E-mail (opcional): ");
                Tutor salvo = tutorService.cadastrar(nome, cpf, telefone, email);
                System.out.println("Tutor cadastrado com ID " + salvo.getIdTutor() + ".");
            }
            case "2" -> listarTutores(tutorService.listarTodos());
            case "3" -> {
                Integer id = lerInteiro(sc, "ID do tutor: ");
                listarTutores(List.of(tutorService.buscarPorId(id)));
            }
            case "4" -> {
                Integer id = lerInteiro(sc, "ID do tutor para alterar: ");
                Tutor atual = tutorService.buscarPorId(id);
                System.out.println("Pressione [ENTER] para manter o valor atual.");
                String nome = lerLinha(sc, "Nome [" + atual.getNome() + "]: ");
                String cpf = lerLinha(sc, "CPF [" + atual.getCpf() + "]: ");
                String tel = lerLinha(sc, "Telefone [" + texto(atual.getTelefone()) + "]: ");
                String email = lerLinha(sc, "E-mail [" + texto(atual.getEmail()) + "]: ");
                tutorService.atualizar(id, nome, cpf, tel, email);
                System.out.println("Tutor atualizado com sucesso.");
            }
            case "5" -> {
                Integer id = lerInteiro(sc, "ID do tutor para excluir: ");
                Tutor atual = tutorService.buscarPorId(id);
                if (confirmar(sc, "Excluir tutor '" + atual.getNome() + "' e seus animais vinculados? (s/n): ")) {
                    tutorService.excluir(id);
                    System.out.println("Tutor excluido.");
                } else {
                    System.out.println("Operacao cancelada.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarTutores(List<Tutor> tutores) {
        List<String[]> rows = new ArrayList<>();
        for (Tutor t : tutores) {
            rows.add(new String[]{
                    String.valueOf(t.getIdTutor()),
                    t.getNome(),
                    t.getCpf(),
                    texto(t.getTelefone()),
                    texto(t.getEmail())
            });
        }
        ConsoleTable.print(new String[]{"ID", "Nome", "CPF", "Telefone", "E-mail"}, rows);
    }

    // ------------------------------------------------------------------ Animais
    private void menuAnimais(Scanner sc) {
        System.out.println("\n--- ANIMAIS ---");
        System.out.println("1. Incluir  2. Listar  3. Buscar por ID  4. Alterar  5. Excluir  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                String nome = lerLinha(sc, "Nome: ");
                String especie = lerLinha(sc, "Especie: ");
                String raca = lerLinha(sc, "Raca (opcional): ");
                String sexo = lerLinha(sc, "Sexo (M/F): ");
                LocalDate nasc = lerDataOpcional(sc, "Data nascimento dd/MM/yyyy (opcional): ");
                BigDecimal peso = lerDecimalOpcional(sc, "Peso em kg (opcional): ");
                listarTutores(tutorService.listarTodos());
                Integer idTutor = lerInteiro(sc, "ID do Tutor responsavel: ");
                Animal salvo = animalService.cadastrar(nome, especie, raca, sexo, nasc, peso, idTutor);
                System.out.println("Animal cadastrado com ID " + salvo.getIdAnimal() + ".");
            }
            case "2" -> listarAnimais(animalService.listarTodos());
            case "3" -> {
                Integer id = lerInteiro(sc, "ID do animal: ");
                listarAnimais(List.of(animalService.buscarPorId(id)));
            }
            case "4" -> {
                Integer id = lerInteiro(sc, "ID do animal para alterar: ");
                Animal atual = animalService.buscarPorId(id);
                System.out.println("Pressione [ENTER] para manter o valor atual.");
                String nome = lerLinha(sc, "Nome [" + atual.getNome() + "]: ");
                String especie = lerLinha(sc, "Especie [" + atual.getEspecie() + "]: ");
                String raca = lerLinha(sc, "Raca [" + texto(atual.getRaca()) + "]: ");
                String sexo = lerLinha(sc, "Sexo [" + atual.getSexo() + "]: ");
                LocalDate nasc = lerDataOpcional(sc, "Data nasc dd/MM/yyyy [" + formatarData(atual.getDataNascimento()) + "]: ");
                BigDecimal peso = lerDecimalOpcional(sc, "Peso [" + (atual.getPeso() == null ? "-" : atual.getPeso()) + "]: ");
                Integer idTutor = lerInteiroOpcional(sc, "ID Tutor [" + atual.getTutor().getIdTutor() + "]: ");
                animalService.atualizar(id, nome, especie, raca, sexo, nasc, peso, idTutor);
                System.out.println("Animal atualizado com sucesso.");
            }
            case "5" -> {
                Integer id = lerInteiro(sc, "ID do animal para excluir: ");
                Animal atual = animalService.buscarPorId(id);
                if (confirmar(sc, "Excluir animal '" + atual.getNome() + "' e seu historico? (s/n): ")) {
                    animalService.excluir(id);
                    System.out.println("Animal excluido.");
                } else {
                    System.out.println("Operacao cancelada.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarAnimais(List<Animal> animais) {
        List<String[]> rows = new ArrayList<>();
        for (Animal a : animais) {
            Integer idade = a.calcularIdade();
            rows.add(new String[]{
                    String.valueOf(a.getIdAnimal()),
                    a.getNome(),
                    a.getEspecie(),
                    texto(a.getRaca()),
                    a.getSexo(),
                    idade == null ? "-" : idade + " ano(s)",
                    a.getPeso() == null ? "-" : a.getPeso() + " kg",
                    a.getTutor().getNome()
            });
        }
        ConsoleTable.print(new String[]{"ID", "Nome", "Especie", "Raca", "Sexo", "Idade", "Peso", "Tutor"}, rows);
    }

    // ------------------------------------------------------------- Veterinarios
    private void menuVeterinarios(Scanner sc) {
        System.out.println("\n--- VETERINARIOS ---");
        System.out.println("1. Incluir  2. Listar  3. Buscar por ID  4. Alterar  5. Excluir  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                String nome = lerLinha(sc, "Nome: ");
                String crmv = lerLinha(sc, "CRMV (ex: CRMV-PE 1234): ");
                String esp = lerLinha(sc, "Especialidade (opcional): ");
                Veterinario salvo = veterinarioService.cadastrar(nome, crmv, esp);
                System.out.println("Veterinario cadastrado com ID " + salvo.getIdVeterinario() + ".");
            }
            case "2" -> listarVeterinarios(veterinarioService.listarTodos());
            case "3" -> {
                Integer id = lerInteiro(sc, "ID do veterinario: ");
                listarVeterinarios(List.of(veterinarioService.buscarPorId(id)));
            }
            case "4" -> {
                Integer id = lerInteiro(sc, "ID do veterinario para alterar: ");
                Veterinario atual = veterinarioService.buscarPorId(id);
                System.out.println("Pressione [ENTER] para manter o valor atual.");
                String nome = lerLinha(sc, "Nome [" + atual.getNome() + "]: ");
                String crmv = lerLinha(sc, "CRMV [" + atual.getCrmv() + "]: ");
                String esp = lerLinha(sc, "Especialidade [" + texto(atual.getEspecialidade()) + "]: ");
                veterinarioService.atualizar(id, nome, crmv, esp);
                System.out.println("Veterinario atualizado.");
            }
            case "5" -> {
                Integer id = lerInteiro(sc, "ID do veterinario para excluir: ");
                Veterinario atual = veterinarioService.buscarPorId(id);
                if (confirmar(sc, "Excluir veterinario '" + atual.getNome() + "'? (s/n): ")) {
                    veterinarioService.excluir(id);
                    System.out.println("Veterinario excluido.");
                } else {
                    System.out.println("Operacao cancelada.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarVeterinarios(List<Veterinario> vets) {
        List<String[]> rows = new ArrayList<>();
        for (Veterinario v : vets) {
            rows.add(new String[]{
                    String.valueOf(v.getIdVeterinario()),
                    v.getNome(),
                    v.getCrmv(),
                    texto(v.getEspecialidade())
            });
        }
        ConsoleTable.print(new String[]{"ID", "Nome", "CRMV", "Especialidade"}, rows);
    }

    // ----------------------------------------------------------------- Servicos
    private void menuServicos(Scanner sc) {
        System.out.println("\n--- SERVICOS ---");
        System.out.println("1. Incluir  2. Listar  3. Buscar por ID  4. Alterar  5. Excluir  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                String desc = lerLinha(sc, "Descricao: ");
                BigDecimal valor = lerDecimalObrigatorio(sc, "Valor (R$): ");
                Servico salvo = servicoService.cadastrar(desc, valor);
                System.out.println("Servico cadastrado com ID " + salvo.getIdServico() + ".");
            }
            case "2" -> listarServicos(servicoService.listarTodos());
            case "3" -> {
                Integer id = lerInteiro(sc, "ID do servico: ");
                listarServicos(List.of(servicoService.buscarPorId(id)));
            }
            case "4" -> {
                Integer id = lerInteiro(sc, "ID do servico para alterar: ");
                Servico atual = servicoService.buscarPorId(id);
                System.out.println("Pressione [ENTER] para manter o valor atual.");
                String desc = lerLinha(sc, "Descricao [" + atual.getDescricao() + "]: ");
                BigDecimal valor = lerDecimalOpcional(sc, "Valor [" + moeda(atual.getValor()) + "]: ");
                servicoService.atualizar(id, desc, valor);
                System.out.println("Servico atualizado.");
            }
            case "5" -> {
                Integer id = lerInteiro(sc, "ID do servico para excluir: ");
                Servico atual = servicoService.buscarPorId(id);
                if (confirmar(sc, "Excluir servico '" + atual.getDescricao() + "'? (s/n): ")) {
                    servicoService.excluir(id);
                    System.out.println("Servico excluido.");
                } else {
                    System.out.println("Operacao cancelada.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarServicos(List<Servico> servicos) {
        List<String[]> rows = new ArrayList<>();
        for (Servico s : servicos) {
            rows.add(new String[]{
                    String.valueOf(s.getIdServico()),
                    s.getDescricao(),
                    moeda(s.getValor())
            });
        }
        ConsoleTable.print(new String[]{"ID", "Descricao", "Valor"}, rows);
    }

    // ---------------------------------------------------------------- Consultas
    private void menuConsultas(Scanner sc) {
        System.out.println("\n--- CONSULTAS ---");
        System.out.println("1. Agendar  2. Listar  3. Buscar por ID  4. Alterar  5. Excluir  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                listarAnimais(animalService.listarTodos());
                Integer idAnimal = lerInteiro(sc, "ID do Animal: ");
                listarVeterinarios(veterinarioService.listarTodos());
                Integer idVet = lerInteiro(sc, "ID do Veterinario: ");
                LocalDateTime dataHora = lerDataHoraObrigatoria(sc, "Data e hora (dd/MM/yyyy HH:mm): ");
                String obs = lerLinha(sc, "Observacoes clinicas (opcional): ");
                listarServicos(servicoService.listarTodos());
                List<Integer> idsServicos = lerListaIds(sc, "IDs dos servicos separados por virgula (opcional): ");
                Consulta salva = consultaService.agendar(dataHora, obs, idAnimal, idVet, idsServicos);
                System.out.println("Consulta agendada com ID " + salva.getIdConsulta()
                        + " | Total: " + moeda(salva.getValorTotal()));
            }
            case "2" -> listarConsultas(consultaService.listarTodas());
            case "3" -> {
                Integer id = lerInteiro(sc, "ID da consulta: ");
                listarConsultas(List.of(consultaService.buscarPorId(id)));
            }
            case "4" -> {
                Integer id = lerInteiro(sc, "ID da consulta para alterar: ");
                Consulta atual = consultaService.buscarPorId(id);
                System.out.println("Pressione [ENTER] para manter o valor atual.");
                LocalDateTime novaData = lerDataHoraOpcional(sc, "Data/hora [" + atual.getDataConsulta().format(FMT_DATA_HORA) + "]: ");
                String novasObs = lerLinha(sc, "Observacoes [" + texto(atual.getObservacoes()) + "]: ");
                Integer novoVet = lerInteiroOpcional(sc, "ID Veterinario [" + atual.getVeterinario().getIdVeterinario() + "]: ");
                String idsStr = lerLinha(sc, "Novos IDs de servicos separados por virgula [ENTER mantem]: ");
                List<Integer> novosServicos = idsStr.isBlank() ? null : parseListaIds(idsStr);
                Consulta salva = consultaService.atualizar(id, novaData, novasObs, novoVet, novosServicos);
                System.out.println("Consulta atualizada. Novo total: " + moeda(salva.getValorTotal()));
            }
            case "5" -> {
                Integer id = lerInteiro(sc, "ID da consulta para excluir: ");
                if (confirmar(sc, "Confirmar exclusao da consulta ID " + id + "? (s/n): ")) {
                    consultaService.excluir(id);
                    System.out.println("Consulta excluida.");
                } else {
                    System.out.println("Operacao cancelada.");
                }
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    private void listarConsultas(List<Consulta> consultas) {
        List<String[]> rows = new ArrayList<>();
        for (Consulta c : consultas) {
            String servs = c.getServicos().isEmpty()
                    ? "-"
                    : c.getServicos().stream().map(Servico::getDescricao).collect(Collectors.joining(", "));
            rows.add(new String[]{
                    String.valueOf(c.getIdConsulta()),
                    c.getDataConsulta().format(FMT_DATA_HORA),
                    c.getAnimal().getNome(),
                    c.getVeterinario().getNome(),
                    servs,
                    moeda(c.getValorTotal()),
                    texto(c.getObservacoes())
            });
        }
        ConsoleTable.print(new String[]{"ID", "Data/Hora", "Animal", "Veterinario", "Servicos", "Total", "Observacoes"}, rows);
    }

    // --------------------------------------------------------------- Relatorios
    private void menuRelatorios(Scanner sc) {
        System.out.println("\n--- HISTORICO E RELATORIOS ---");
        System.out.println("1. Historico por Animal  2. Resumo Gerencial  3. Logs de Auditoria  0. Voltar");
        String op = lerLinha(sc, "Opcao: ");
        switch (op) {
            case "1" -> {
                listarAnimais(animalService.listarTodos());
                Integer idAnimal = lerInteiro(sc, "ID do Animal: ");
                listarConsultas(consultaService.historicoPorAnimal(idAnimal));
            }
            case "2" -> {
                RelatorioClinica r = consultaService.gerarRelatorio();
                System.out.println("\n=== RESUMO GERENCIAL GITVET ===");
                System.out.println("Tutores cadastrados:       " + r.totalTutores());
                System.out.println("Animais cadastrados:       " + r.totalAnimais());
                System.out.println("Veterinarios cadastrados:  " + r.totalVeterinarios());
                System.out.println("Total de consultas:        " + r.totalConsultas());
                System.out.println("Faturamento total (SUM):   " + moeda(r.faturamentoTotal()));
                System.out.println("Media por consulta (AVG):  " + moeda(r.mediaConsulta()));
                System.out.println("Maior consulta (MAX):      " + moeda(r.maiorConsulta()));
                System.out.println("Menor consulta (MIN):      " + moeda(r.menorConsulta()));
            }
            case "3" -> {
                List<String[]> rows = new ArrayList<>();
                for (LogConsulta l : consultaService.listarLogs()) {
                    rows.add(new String[]{
                            String.valueOf(l.getIdLog()),
                            l.getDataLog().format(FMT_DATA_HORA),
                            texto(l.getDescricao())
                    });
                }
                ConsoleTable.print(new String[]{"ID", "Data/Hora", "Descricao"}, rows);
            }
            case "0" -> {
            }
            default -> System.out.println("Opcao invalida.");
        }
    }

    // --------------------------------------------------------- Helpers de input
    private String lerLinha(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private boolean confirmar(Scanner sc, String prompt) {
        String resp = lerLinha(sc, prompt).toLowerCase();
        return resp.equals("s") || resp.equals("sim");
    }

    private Integer lerInteiro(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valor inteiro invalido: " + raw);
        }
    }

    private Integer lerInteiroOpcional(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        if (raw.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Valor inteiro invalido: " + raw);
        }
    }

    private BigDecimal lerDecimalObrigatorio(Scanner sc, String prompt) {
        BigDecimal valor = lerDecimalOpcional(sc, prompt);
        if (valor == null) {
            throw new IllegalArgumentException("Valor numerico obrigatorio.");
        }
        return valor;
    }

    private BigDecimal lerDecimalOpcional(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        if (raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Numero invalido: " + raw);
        }
    }

    private LocalDate lerDataOpcional(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        if (raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw, FMT_DATA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data invalida. Use o formato dd/MM/yyyy.");
        }
    }

    private LocalDateTime lerDataHoraObrigatoria(Scanner sc, String prompt) {
        LocalDateTime dt = lerDataHoraOpcional(sc, prompt);
        if (dt == null) {
            throw new IllegalArgumentException("Data e hora obrigatorias.");
        }
        return dt;
    }

    private LocalDateTime lerDataHoraOpcional(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        if (raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw, FMT_DATA_HORA);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Data/hora invalida. Use o formato dd/MM/yyyy HH:mm.");
        }
    }

    private List<Integer> lerListaIds(Scanner sc, String prompt) {
        String raw = lerLinha(sc, prompt);
        return parseListaIds(raw);
    }

    private List<Integer> parseListaIds(String raw) {
        List<Integer> ids = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return ids;
        }
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                try {
                    ids.add(Integer.parseInt(trimmed));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("ID de servico invalido: " + trimmed);
                }
            }
        }
        return ids;
    }

    private String texto(String valor) {
        return (valor == null || valor.isBlank()) ? "-" : valor;
    }

    private String formatarData(LocalDate data) {
        return data == null ? "-" : data.format(FMT_DATA);
    }

    private String moeda(BigDecimal valor) {
        BigDecimal v = (valor == null ? BigDecimal.ZERO : valor).setScale(2, RoundingMode.HALF_UP);
        return "R$ " + v.toPlainString().replace(".", ",");
    }
}
