package br.unisinos.redes;

public interface ModulacaoDigital {
    // Mapeia bits em símbolos complexos na constelação.
    SimboloComplexo[] modular(int[] bits);

    // Recupera bits a partir dos símbolos recebidos.
    int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados);

    // Retorna o nome da modulação digital.
    String getNome();

    // Retorna quantidade de bits por símbolo.
    int getBitsPorSimbolo();

    // Retorna a eficiência espectral teórica da modulação.
    double getEficienciaEspectral();

    class SimboloComplexo {
        private final double i;
        private final double q;

        // Inicializa coordenadas em fase e quadratura.
        public SimboloComplexo(double i, double q) {
            this.i = i;
            this.q = q;
        }

        // Retorna a componente em fase I.
        public double getI() {
            return i;
        }

        // Retorna a componente em quadratura Q.
        public double getQ() {
            return q;
        }
    }

    class BPSK implements ModulacaoDigital {
        // Mapeia cada bit em fase positiva ou negativa.
        @Override
        public SimboloComplexo[] modular(int[] bits) {
            SimboloComplexo[] simbolos = new SimboloComplexo[bits.length];
            for (int i = 0; i < bits.length; i++) {
                double componenteI = (bits[i] == 1) ? 1.0 : -1.0;
                simbolos[i] = new SimboloComplexo(componenteI, 0.0);
            }
            return simbolos;
        }

        // Decide cada bit pelo sinal do eixo I.
        @Override
        public int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados) {
            int[] bits = new int[totalBitsEsperados];
            for (int i = 0; i < totalBitsEsperados; i++) {
                bits[i] = (simbolos[i].getI() >= 0.0) ? 1 : 0;
            }
            return bits;
        }

        // Retorna o nome da modulação BPSK.
        @Override
        public String getNome() {
            return "BPSK";
        }

        // Retorna um bit por símbolo transmitido.
        @Override
        public int getBitsPorSimbolo() {
            return 1;
        }

        // Retorna eficiência espectral base do BPSK.
        @Override
        public double getEficienciaEspectral() {
            return 1.0;
        }
    }

    class QPSK implements ModulacaoDigital {
        private static final double FATOR_NORMALIZACAO = 1.0 / Math.sqrt(2.0);

        // Agrupa dois bits por símbolo nos quatro quadrantes.
        @Override
        public SimboloComplexo[] modular(int[] bits) {
            int numSimbolos = (int) Math.ceil(bits.length / 2.0);
            SimboloComplexo[] simbolos = new SimboloComplexo[numSimbolos];

            for (int i = 0; i < numSimbolos; i++) {
                int b0 = bits[i * 2];
                int b1 = (i * 2 + 1 < bits.length) ? bits[i * 2 + 1] : 0;

                double compI = (b0 == 1) ? FATOR_NORMALIZACAO : -FATOR_NORMALIZACAO;
                double compQ = (b1 == 1) ? FATOR_NORMALIZACAO : -FATOR_NORMALIZACAO;
                simbolos[i] = new SimboloComplexo(compI, compQ);
            }
            return simbolos;
        }

        // Extrai dois bits pelos sinais de I e Q.
        @Override
        public int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados) {
            int[] bits = new int[totalBitsEsperados];
            int indice = 0;

            for (SimboloComplexo simbolo : simbolos) {
                if (indice < totalBitsEsperados) {
                    bits[indice++] = (simbolo.getI() >= 0.0) ? 1 : 0;
                }
                if (indice < totalBitsEsperados) {
                    bits[indice++] = (simbolo.getQ() >= 0.0) ? 1 : 0;
                }
            }
            return bits;
        }

        // Retorna o nome da modulação QPSK.
        @Override
        public String getNome() {
            return "QPSK";
        }

        // Retorna dois bits por símbolo transmitido.
        @Override
        public int getBitsPorSimbolo() {
            return 2;
        }

        // Retorna eficiência espectral base do QPSK.
        @Override
        public double getEficienciaEspectral() {
            return 2.0;
        }
    }

    class QAM16 implements ModulacaoDigital {
        private static final double FATOR_NORMALIZACAO = 1.0 / Math.sqrt(10.0);

        // Converte dois bits em um nível normalizado.
        private double mapearDoisBitsParaNivel(int b0, int b1) {
            if (b0 == 0 && b1 == 0) {
                return -3.0 * FATOR_NORMALIZACAO;
            } else if (b0 == 0 && b1 == 1) {
                return -1.0 * FATOR_NORMALIZACAO;
            } else if (b0 == 1 && b1 == 1) {
                return 1.0 * FATOR_NORMALIZACAO;
            } else {
                return 3.0 * FATOR_NORMALIZACAO;
            }
        }

        // Recupera dois bits usando limiares de decisão.
        private int[] mapearNivelParaDoisBits(double valor) {
            double nivel = valor / FATOR_NORMALIZACAO;
            if (nivel < -2.0) {
                return new int[]{0, 0};
            } else if (nivel < 0.0) {
                return new int[]{0, 1};
            } else if (nivel < 2.0) {
                return new int[]{1, 1};
            } else {
                return new int[]{1, 0};
            }
        }

        // Mapeia quatro bits por símbolo na grade 16-QAM.
        @Override
        public SimboloComplexo[] modular(int[] bits) {
            int numSimbolos = (int) Math.ceil(bits.length / 4.0);
            SimboloComplexo[] simbolos = new SimboloComplexo[numSimbolos];

            for (int i = 0; i < numSimbolos; i++) {
                int b0 = bits[i * 4];
                int b1 = (i * 4 + 1 < bits.length) ? bits[i * 4 + 1] : 0;
                int b2 = (i * 4 + 2 < bits.length) ? bits[i * 4 + 2] : 0;
                int b3 = (i * 4 + 3 < bits.length) ? bits[i * 4 + 3] : 0;

                double compI = mapearDoisBitsParaNivel(b0, b1);
                double compQ = mapearDoisBitsParaNivel(b2, b3);
                simbolos[i] = new SimboloComplexo(compI, compQ);
            }
            return simbolos;
        }

        // Demodula quatro bits por símbolo nos dois eixos.
        @Override
        public int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados) {
            int[] bits = new int[totalBitsEsperados];
            int indice = 0;

            for (SimboloComplexo simbolo : simbolos) {
                int[] bitsI = mapearNivelParaDoisBits(simbolo.getI());
                int[] bitsQ = mapearNivelParaDoisBits(simbolo.getQ());

                if (indice < totalBitsEsperados) bits[indice++] = bitsI[0];
                if (indice < totalBitsEsperados) bits[indice++] = bitsI[1];
                if (indice < totalBitsEsperados) bits[indice++] = bitsQ[0];
                if (indice < totalBitsEsperados) bits[indice++] = bitsQ[1];
            }
            return bits;
        }

        // Retorna o nome da modulação 16-QAM.
        @Override
        public String getNome() {
            return "16-QAM";
        }

        // Retorna quatro bits por símbolo transmitido.
        @Override
        public int getBitsPorSimbolo() {
            return 4;
        }

        // Retorna eficiência espectral base do 16-QAM.
        @Override
        public double getEficienciaEspectral() {
            return 4.0;
        }
    }
}
