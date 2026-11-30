package br.unisinos.redes;

import br.unisinos.redes.SimuladorTransmissao.ResultadoSimulacao;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.BasicStroke;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GeradorRelatorio {
    private final String diretorioSaida;

    // Cria o diretório de saída caso não exista.
    public GeradorRelatorio(String diretorioSaida) {
        this.diretorioSaida = diretorioSaida;
        File dir = new File(diretorioSaida);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // Exporta os resultados numéricos para arquivo CSV.
    public void exportarCSV(List<ResultadoSimulacao> resultados, String nomeArquivo) throws IOException {
        File arquivo = new File(diretorioSaida, nomeArquivo);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            writer.write("Codificacao;Modulacao;SNR_dB;Total_Bits;Bits_Errados;BER;Eficiencia_Espectral_bps_Hz;Total_Simbolos\n");
            for (ResultadoSimulacao r : resultados) {
                writer.write(String.format(Locale.US, "%s;%s;%.1f;%d;%d;%.8f;%.2f;%d\n",
                        r.getNomeCodificacao(),
                        r.getNomeModulacao(),
                        r.getSnrDb(),
                        r.getTotalBits(),
                        r.getBitsErrados(),
                        r.getBer(),
                        r.getEficienciaEspectralEfetiva(),
                        r.getTotalSimbolosTransmitidos()));
            }
        }
    }

    // Salva log detalhado e tabela consolidada em texto.
    public void exportarLogTexto(List<ResultadoSimulacao> resultados, String logDetalhado, String nomeArquivo) throws IOException {
        File arquivo = new File(diretorioSaida, nomeArquivo);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            writer.write(logDetalhado);
            writer.write("\n====================================================================================================\n");
            writer.write("TABELA CONSOLIDADA DE RESULTADOS (BER x SNR x EFICIENCIA ESPECTRAL)\n");
            writer.write("====================================================================================================\n");
            writer.write(String.format("%-22s | %-8s | %-6s | %-10s | %-10s | %-12s | %-12s\n",
                    "Codificacao", "Modulacao", "SNR", "TotalBits", "Erros", "BER", "Efic(b/s/Hz)"));
            writer.write("----------------------------------------------------------------------------------------------------\n");
            for (ResultadoSimulacao r : resultados) {
                writer.write(String.format(Locale.US, "%-22s | %-8s | %4.1f dB | %-10d | %-10d | %.6e | %-12.2f\n",
                        r.getNomeCodificacao(),
                        r.getNomeModulacao(),
                        r.getSnrDb(),
                        r.getTotalBits(),
                        r.getBitsErrados(),
                        r.getBer(),
                        r.getEficienciaEspectralEfetiva()));
            }
        }
    }

    // Gera gráfico logarítmico de BER por SNR.
    public void gerarGraficoBerPorEsquema(List<ResultadoSimulacao> resultados,
                                          String filtroCodificacao,
                                          String titulo,
                                          String nomeArquivoPng) throws IOException {
        Map<String, XYSeries> seriesMap = new LinkedHashMap<>();

        for (ResultadoSimulacao r : resultados) {
            if (filtroCodificacao != null && !r.getNomeCodificacao().equals(filtroCodificacao)) {
                continue;
            }
            String nomeSerie = r.getChaveEsquema();
            XYSeries serie = seriesMap.computeIfAbsent(nomeSerie, XYSeries::new);
            double berPlotavel = Math.max(r.getBer(), 1e-6);
            serie.add(r.getSnrDb(), berPlotavel);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        for (XYSeries serie : seriesMap.values()) {
            dataset.addSeries(serie);
        }

        JFreeChart chart = ChartFactory.createXYLineChart(
                titulo,
                "SNR (dB)",
                "Taxa de Erro de Bits - BER (escala log)",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        LogarithmicAxis eixoY = new LogarithmicAxis("Taxa de Erro de Bits - BER (escala log)");
        eixoY.setAllowNegativesFlag(false);
        eixoY.setStrictValuesFlag(false);
        plot.setRangeAxis(eixoY);

        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            renderer.setSeriesStroke(i, new BasicStroke(2.2f));
            renderer.setSeriesShapesVisible(i, true);
        }
        plot.setRenderer(renderer);

        File arquivo = new File(diretorioSaida, nomeArquivoPng);
        ChartUtils.saveChartAsPNG(arquivo, chart, 1000, 650);
    }

    // Gera gráfico de barras da eficiência espectral.
    public void gerarGraficoEficienciaEspectral(List<ResultadoSimulacao> resultados, String nomeArquivoPng) throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<String, Double> eficienciasUnicas = new LinkedHashMap<>();

        for (ResultadoSimulacao r : resultados) {
            eficienciasUnicas.putIfAbsent(r.getChaveEsquema(), r.getEficienciaEspectralEfetiva());
        }

        for (Map.Entry<String, Double> entry : eficienciasUnicas.entrySet()) {
            dataset.addValue(entry.getValue(), "Eficiência Espectral (bits/s/Hz)", entry.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Comparativo de Eficiência Espectral por Esquema",
                "Esquema (Codificação + Modulação)",
                "Eficiência Espectral (bits/s/Hz)",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setRangeGridlinesVisible(true);

        File arquivo = new File(diretorioSaida, nomeArquivoPng);
        ChartUtils.saveChartAsPNG(arquivo, chart, 1100, 600);
    }
}
