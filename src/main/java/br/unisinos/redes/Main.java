package br.unisinos.redes;

import br.unisinos.redes.CodificacaoCanal.AMI;
import br.unisinos.redes.CodificacaoCanal.Manchester;
import br.unisinos.redes.CodificacaoCanal.SemCodificacao;
import br.unisinos.redes.ModulacaoDigital.BPSK;
import br.unisinos.redes.ModulacaoDigital.QAM16;
import br.unisinos.redes.ModulacaoDigital.QPSK;
import br.unisinos.redes.SimuladorTransmissao.ConversorAscii;
import br.unisinos.redes.SimuladorTransmissao.ResultadoSimulacao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Main {

    // Repete a mensagem base para ampliar amostra estatística.
    private static String gerarCargaMensagem(String mensagemBase, int repeticoes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < repeticoes; i++) {
            sb.append(mensagemBase);
            if (i < repeticoes - 1) {
                sb.append(" | ");
            }
        }
        return sb.toString();
    }

    // Configura cenários, executa simulações e gera relatórios.
    public static void main(String[] args) {
        String mensagemBase = "UNISINOS - Redes de Computadores - Transmissao Digital 2026/2";
        String mensagemSimulacao = gerarCargaMensagem(mensagemBase, 400);

        SimuladorTransmissao simulador = new SimuladorTransmissao(42L);
        ConversorAscii conversor = simulador.getConversorAscii();

        List<CodificacaoCanal> codificadores = Arrays.asList(
                new SemCodificacao(),
                new Manchester(),
                new AMI()
        );

        List<ModulacaoDigital> moduladores = Arrays.asList(
                new BPSK(),
                new QPSK(),
                new QAM16()
        );

        double[] faixaSnrDb = {0.0, 2.0, 4.0, 6.0, 8.0, 10.0, 12.0, 14.0, 16.0};
        List<ResultadoSimulacao> todosResultados = new ArrayList<>();
        StringBuilder logExecucao = new StringBuilder();

        int[] bitsExemplo = conversor.textoParaBits(mensagemBase);
        logExecucao.append("=== DEMONSTRACAO DE CONVERSAO ASCII -> BINARIO ===\n");
        logExecucao.append("Mensagem Original: ").append(mensagemBase).append("\n");
        logExecucao.append("Total de Caracteres: ").append(mensagemBase.length()).append("\n");
        logExecucao.append("Total de Bits (8 bits/char): ").append(bitsExemplo.length).append("\n");
        logExecucao.append("Amostra Binaria: ").append(conversor.formatarBits(bitsExemplo, 64)).append("\n\n");

        logExecucao.append("=== EXECUCAO DAS SIMULACOES (CARGA DE ")
                .append(mensagemSimulacao.length() * 8)
                .append(" BITS POR PONTO SNR) ===\n");

        for (CodificacaoCanal codificador : codificadores) {
            for (ModulacaoDigital modulador : moduladores) {
                for (double snrDb : faixaSnrDb) {
                    ResultadoSimulacao resultado = simulador.executar(
                            mensagemSimulacao,
                            codificador,
                            modulador,
                            snrDb
                    );
                    todosResultados.add(resultado);

                    String linha = String.format(Locale.US,
                            "[%-20s | %-6s] SNR=%4.1f dB | Erros=%6d/%-6d | BER=%.6e | Efic=%.2f bps/Hz",
                            resultado.getNomeCodificacao(),
                            resultado.getNomeModulacao(),
                            resultado.getSnrDb(),
                            resultado.getBitsErrados(),
                            resultado.getTotalBits(),
                            resultado.getBer(),
                            resultado.getEficienciaEspectralEfetiva()
                    );
                    System.out.println(linha);
                    logExecucao.append(linha).append("\n");
                }
            }
        }

        GeradorRelatorio relatorio = new GeradorRelatorio("output");
        try {
            relatorio.exportarCSV(todosResultados, "resultados_simulacao.csv");
            relatorio.exportarLogTexto(todosResultados, logExecucao.toString(), "log_execucao.txt");
            relatorio.gerarGraficoBerPorEsquema(
                    todosResultados,
                    "Sem Codificação (NRZ)",
                    "BER x SNR - Comparação entre Modulações (Sem Codificação)",
                    "grafico_ber_modulacoes.png"
            );
            relatorio.gerarGraficoBerPorEsquema(
                    todosResultados,
                    null,
                    "BER x SNR - Comparação Geral (Codificação de Canal + Modulação)",
                    "grafico_ber_geral.png"
            );
            relatorio.gerarGraficoEficienciaEspectral(
                    todosResultados,
                    "grafico_eficiencia_espectral.png"
            );
            System.out.println("\nArquivos de relatorio e graficos gerados com sucesso na pasta 'output/'.");
        } catch (IOException e) {
            System.err.println("Erro ao gerar arquivos de relatorio: " + e.getMessage());
        }
    }
}
