package br.unisinos.redes;

import br.unisinos.redes.ModulacaoDigital.SimboloComplexo;
import java.nio.charset.StandardCharsets;

public class SimuladorTransmissao {
    private final ConversorAscii conversorAscii;
    private final CanalAWGN canalAWGN;

    public SimuladorTransmissao(long sementeRuido) {
        this.conversorAscii = new ConversorAscii();
        this.canalAWGN = new CanalAWGN(sementeRuido);
    }

    public ResultadoSimulacao executar(String mensagemAscii,
                                       CodificacaoCanal codificador,
                                       ModulacaoDigital modulador,
                                       double snrDb) {
        int[] bitsOriginais = conversorAscii.textoParaBits(mensagemAscii);
        int[] bitsCodificados = codificador.codificar(bitsOriginais);
        SimboloComplexo[] simbolosTransmitidos = modulador.modular(bitsCodificados);
        SimboloComplexo[] simbolosRecebidos = canalAWGN.transmitir(simbolosTransmitidos, snrDb);
        int[] bitsDemodulados = modulador.demodular(simbolosRecebidos, bitsCodificados.length);
        int[] bitsDecodificados = codificador.decodificar(bitsDemodulados);

        int erros = contarErrosBits(bitsOriginais, bitsDecodificados);
        double ber = (bitsOriginais.length == 0) ? 0.0 : (double) erros / bitsOriginais.length;
        double eficienciaEfetiva = modulador.getEficienciaEspectral() * codificador.getTaxaCodificacao();

        String textoRecuperado = conversorAscii.bitsParaTexto(bitsDecodificados);
        String amostraTexto = textoRecuperado.length() > 45
                ? textoRecuperado.substring(0, 45) + "..."
                : textoRecuperado;

        return new ResultadoSimulacao(
                codificador.getNome(),
                modulador.getNome(),
                snrDb,
                bitsOriginais.length,
                erros,
                ber,
                eficienciaEfetiva,
                simbolosTransmitidos.length,
                amostraTexto
        );
    }

    private int contarErrosBits(int[] bitsOriginais, int[] bitsRecebidos) {
        int tamanho = Math.min(bitsOriginais.length, bitsRecebidos.length);
        int erros = 0;
        for (int i = 0; i < tamanho; i++) {
            if (bitsOriginais[i] != bitsRecebidos[i]) {
                erros++;
            }
        }
        return erros;
    }

    public ConversorAscii getConversorAscii() {
        return conversorAscii;
    }

    public static class ConversorAscii {
        public int[] textoParaBits(String mensagem) {
            byte[] bytes = mensagem.getBytes(StandardCharsets.US_ASCII);
            int[] bits = new int[bytes.length * 8];
            int indice = 0;

            for (byte b : bytes) {
                for (int pos = 7; pos >= 0; pos--) {
                    bits[indice++] = (b >> pos) & 1;
                }
            }
            return bits;
        }

        public String bitsParaTexto(int[] bits) {
            int totalBytes = bits.length / 8;
            byte[] bytes = new byte[totalBytes];

            for (int i = 0; i < totalBytes; i++) {
                int valorByte = 0;
                for (int pos = 0; pos < 8; pos++) {
                    valorByte = (valorByte << 1) | (bits[i * 8 + pos] & 1);
                }
                bytes[i] = (byte) valorByte;
            }
            return new String(bytes, StandardCharsets.US_ASCII);
        }

        public String formatarBits(int[] bits, int limite) {
            StringBuilder sb = new StringBuilder();
            int max = Math.min(bits.length, limite);
            for (int i = 0; i < max; i++) {
                sb.append(bits[i]);
                if ((i + 1) % 8 == 0 && i + 1 < max) {
                    sb.append(" ");
                }
            }
            if (bits.length > limite) {
                sb.append("...");
            }
            return sb.toString();
        }
    }

    public static class ResultadoSimulacao {
        private final String nomeCodificacao;
        private final String nomeModulacao;
        private final double snrDb;
        private final int totalBits;
        private final int bitsErrados;
        private final double ber;
        private final double eficienciaEspectralEfetiva;
        private final int totalSimbolosTransmitidos;
        private final String mensagemRecuperadaAmostra;

        public ResultadoSimulacao(String nomeCodificacao,
                                  String nomeModulacao,
                                  double snrDb,
                                  int totalBits,
                                  int bitsErrados,
                                  double ber,
                                  double eficienciaEspectralEfetiva,
                                  int totalSimbolosTransmitidos,
                                  String mensagemRecuperadaAmostra) {
            this.nomeCodificacao = nomeCodificacao;
            this.nomeModulacao = nomeModulacao;
            this.snrDb = snrDb;
            this.totalBits = totalBits;
            this.bitsErrados = bitsErrados;
            this.ber = ber;
            this.eficienciaEspectralEfetiva = eficienciaEspectralEfetiva;
            this.totalSimbolosTransmitidos = totalSimbolosTransmitidos;
            this.mensagemRecuperadaAmostra = mensagemRecuperadaAmostra;
        }

        public String getNomeCodificacao() {
            return nomeCodificacao;
        }

        public String getNomeModulacao() {
            return nomeModulacao;
        }

        public String getChaveEsquema() {
            return nomeCodificacao + " + " + nomeModulacao;
        }

        public double getSnrDb() {
            return snrDb;
        }

        public int getTotalBits() {
            return totalBits;
        }

        public int getBitsErrados() {
            return bitsErrados;
        }

        public double getBer() {
            return ber;
        }

        public double getEficienciaEspectralEfetiva() {
            return eficienciaEspectralEfetiva;
        }

        public int getTotalSimbolosTransmitidos() {
            return totalSimbolosTransmitidos;
        }

        public String getMensagemRecuperadaAmostra() {
            return mensagemRecuperadaAmostra;
        }
    }
}
