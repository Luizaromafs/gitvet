package com.gitvet.service;

import com.gitvet.model.Animal;
import com.gitvet.model.Tutor;
import com.gitvet.repository.AnimalRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final TutorService tutorService;

    public AnimalService(AnimalRepository animalRepository, TutorService tutorService) {
        this.animalRepository = animalRepository;
        this.tutorService = tutorService;
    }

    @Transactional
    public Animal cadastrar(String nome, String especie, String raca, String sexo,
                            LocalDate dataNascimento, BigDecimal peso, Integer idTutor) {
        String nomeLimpo = exigirTexto(nome, "Nome do animal e obrigatorio.");
        String especieLimpa = exigirTexto(especie, "Especie e obrigatoria.");
        String sexoNormalizado = validarSexo(sexo);
        validarPeso(peso);

        if (idTutor == null) {
            throw new IllegalArgumentException("Um animal nao pode existir sem um tutor valido.");
        }
        Tutor tutor = tutorService.buscarPorId(idTutor);
        String racaLimpa = (raca == null || raca.isBlank()) ? null : raca.trim();

        return animalRepository.save(
                new Animal(nomeLimpo, especieLimpa, racaLimpa, sexoNormalizado, dataNascimento, peso, tutor)
        );
    }

    public List<Animal> listarTodos() {
        return animalRepository.findAll();
    }

    public Animal buscarPorId(Integer id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Animal nao encontrado para o ID: " + id));
    }

    @Transactional
    public Animal atualizar(Integer id, String nome, String especie, String raca, String sexo,
                            LocalDate dataNascimento, BigDecimal peso, Integer idTutor) {
        Animal animal = buscarPorId(id);

        if (nome != null && !nome.isBlank()) {
            animal.setNome(nome.trim());
        }
        if (especie != null && !especie.isBlank()) {
            animal.setEspecie(especie.trim());
        }
        if (raca != null && !raca.isBlank()) {
            animal.setRaca(raca.trim());
        }
        if (sexo != null && !sexo.isBlank()) {
            animal.setSexo(validarSexo(sexo));
        }
        if (dataNascimento != null) {
            animal.setDataNascimento(dataNascimento);
        }
        if (peso != null) {
            validarPeso(peso);
            animal.setPeso(peso);
        }
        if (idTutor != null) {
            animal.setTutor(tutorService.buscarPorId(idTutor));
        }

        return animalRepository.save(animal);
    }

    @Transactional
    public void excluir(Integer id) {
        Animal animal = buscarPorId(id);
        animalRepository.delete(animal);
    }

    private String exigirTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor.trim();
    }

    private String validarSexo(String sexo) {
        if (sexo == null || sexo.isBlank()) {
            throw new IllegalArgumentException("Sexo e obrigatorio (M ou F).");
        }
        String s = sexo.trim().toUpperCase();
        if (!s.equals("M") && !s.equals("F")) {
            throw new IllegalArgumentException("Sexo invalido. Informe 'M' ou 'F'.");
        }
        return s;
    }

    private void validarPeso(BigDecimal peso) {
        if (peso != null && peso.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero.");
        }
    }
}
