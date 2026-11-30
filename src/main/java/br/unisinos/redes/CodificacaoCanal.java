package br.unisinos.redes;

public interface CodificacaoCanal {
    int[] codificar(int[] bits);
    int[] decodificar(int[] dadosCodificados);
    String getNome();
    double getTaxaCodificacao();

    class SemCodificacao implements CodificacaoCanal {
        @Override
        public int[] codificar(int[] bits) {
            int[] copia = new int[bits.length];
            System.arraycopy(bits, 0, copia, 0, bits.length);
            return copia;
        }

        @Override
        public int[] decodificar(int[] dadosCodificados) {
            int[] copia = new int[dadosCodificados.length];
            System.arraycopy(dadosCodificados, 0, copia, 0, dadosCodificados.length);
            return copia;
        }

        @Override
        public String getNome() {
            return "Sem Codificação (NRZ)";
        }

        @Override
        public double getTaxaCodificacao() {
            return 1.0;
        }
    }

    class Manchester implements CodificacaoCanal {
        @Override
        public int[] codificar(int[] bits) {
            int[] codificado = new int[bits.length * 2];
            for (int i = 0; i < bits.length; i++) {
                if (bits[i] == 0) {
                    codificado[i * 2] = 0;
                    codificado[i * 2 + 1] = 1;
                } else {
                    codificado[i * 2] = 1;
                    codificado[i * 2 + 1] = 0;
                }
            }
            return codificado;
        }

        @Override
        public int[] decodificar(int[] dadosCodificados) {
            int totalBits = dadosCodificados.length / 2;
            int[] decodificado = new int[totalBits];
            for (int i = 0; i < totalBits; i++) {
                int primeiro = dadosCodificados[i * 2];
                int segundo = dadosCodificados[i * 2 + 1];
                if (primeiro == 1 && segundo == 0) {
                    decodificado[i] = 1;
                } else {
                    decodificado[i] = 0;
                }
            }
            return decodificado;
        }

        @Override
        public String getNome() {
            return "Manchester";
        }

        @Override
        public double getTaxaCodificacao() {
            return 0.5;
        }
    }

    class AMI implements CodificacaoCanal {
        @Override
        public int[] codificar(int[] bits) {
            int[] codificado = new int[bits.length * 2];
            int polaridadeAtual = 1;

            for (int i = 0; i < bits.length; i++) {
                if (bits[i] == 0) {
                    codificado[i * 2] = 0;
                    codificado[i * 2 + 1] = 0;
                } else {
                    if (polaridadeAtual == 1) {
                        codificado[i * 2] = 0;
                        codificado[i * 2 + 1] = 1;
                        polaridadeAtual = -1;
                    } else {
                        codificado[i * 2] = 1;
                        codificado[i * 2 + 1] = 0;
                        polaridadeAtual = 1;
                    }
                }
            }
            return codificado;
        }

        @Override
        public int[] decodificar(int[] dadosCodificados) {
            int totalBits = dadosCodificados.length / 2;
            int[] decodificado = new int[totalBits];

            for (int i = 0; i < totalBits; i++) {
                int b0 = dadosCodificados[i * 2];
                int b1 = dadosCodificados[i * 2 + 1];
                decodificado[i] = (b0 == 0 && b1 == 0) ? 0 : 1;
            }
            return decodificado;
        }

        @Override
        public String getNome() {
            return "AMI Bipolar";
        }

        @Override
        public double getTaxaCodificacao() {
            return 0.5;
        }
    }
}
