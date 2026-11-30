package br.unisinos.redes;

public interface CodificacaoCanal {
    // Codifica vetor de bits para transmissão no canal.
    int[] codificar(int[] bits);

    // Decodifica sinais recebidos de volta para bits.
    int[] decodificar(int[] dadosCodificados);

    // Retorna o nome da técnica de codificação.
    String getNome();

    // Retorna a taxa de codificação do esquema.
    double getTaxaCodificacao();

    class SemCodificacao implements CodificacaoCanal {
        // Copia os bits originais sem alteração.
        @Override
        public int[] codificar(int[] bits) {
            int[] copia = new int[bits.length];
            System.arraycopy(bits, 0, copia, 0, bits.length);
            return copia;
        }

        // Retorna os bits recebidos sem alteração.
        @Override
        public int[] decodificar(int[] dadosCodificados) {
            int[] copia = new int[dadosCodificados.length];
            System.arraycopy(dadosCodificados, 0, copia, 0, dadosCodificados.length);
            return copia;
        }

        // Retorna o nome do esquema NRZ.
        @Override
        public String getNome() {
            return "Sem Codificação (NRZ)";
        }

        // Retorna taxa unitária sem redundância.
        @Override
        public double getTaxaCodificacao() {
            return 1.0;
        }
    }

    class Manchester implements CodificacaoCanal {
        // Converte cada bit em transição de dois sinais.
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

        // Recupera bits originais a partir das transições Manchester.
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

        // Retorna o nome da codificação Manchester.
        @Override
        public String getNome() {
            return "Manchester";
        }

        // Retorna taxa de codificação pela metade.
        @Override
        public double getTaxaCodificacao() {
            return 0.5;
        }
    }

    class AMI implements CodificacaoCanal {
        // Codifica bits alternando a polaridade dos uns.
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

        // Decodifica pares bipolares de volta para bits.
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

        // Retorna o nome da codificação AMI Bipolar.
        @Override
        public String getNome() {
            return "AMI Bipolar";
        }

        // Retorna taxa de codificação pela metade.
        @Override
        public double getTaxaCodificacao() {
            return 0.5;
        }
    }
}
