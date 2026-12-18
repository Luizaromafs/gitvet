package com.gitvet.service;

import java.math.BigDecimal;

public record RelatorioClinica(
        long totalTutores,
        long totalAnimais,
        long totalVeterinarios,
        long totalConsultas,
        BigDecimal faturamentoTotal,
        BigDecimal mediaConsulta,
        BigDecimal maiorConsulta,
        BigDecimal menorConsulta
) {
}
