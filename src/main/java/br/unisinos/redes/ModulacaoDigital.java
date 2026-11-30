package br.unisinos.redes;

public interface ModulacaoDigital {
    SimboloComplexo[] modular(int[] bits);
    int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados);
    String getNome();
    int getBitsPorSimbolo();
    double getEficienciaEspectral();

    class SimboloComplexo {
        private final double i;
        private final double q;

        public SimboloComplexo(double i, double q) {
            this.i = i;
            this.q = q;
        }

        public double getI() {
            return i;
        }

        public double getQ() {
            return q;
        }
    }

    class BPSK implements ModulacaoDigital {
        @Override
        public SimboloComplexo[] modular(int[] bits) {
            SimboloComplexo[] simbolos = new SimboloComplexo[bits.length];
            for (int i = 0; i < bits.length; i++) {
                double componenteI = (bits[i] == 1) ? 1.0 : -1.0;
                simbolos[i] = new SimboloComplexo(componenteI, 0.0);
            }
            return simbolos;
        }

        @Override
        public int[] demodular(SimboloComplexo[] simbolos, int totalBitsEsperados) {
            int[] bits = new int[totalBitsEsperados];
            for (int i = 0; i < totalBitsEsperados; i++) {
                bits[i] = (simbolos[i].getI() >= 0.0) ? 1 : 0;
            }
            return bits;
        }

        @Override
        public String getNome() {
            return "BPSK";
        }

        @Override
        public int getBitsPorSimbolo() {
            return 1;
        }

        @Override
        public double getEficienciaEspectral() {
            return 1.0;
        }
    }

    class QPSK implements ModulacaoDigital {
        private static final double FATOR_NORMALIZACAO = 1.0 / Math.sqrt(2.0);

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

        @Override
        public String getNome() {
            return "QPSK";
        }

        @Override
        public int getBitsPorSimbolo() {
            return 2;
        }

        @Override
        public double getEficienciaEspectral() {
            return 2.0;
        }
    }

    class QAM16 implements ModulacaoDigital {
        private static final double FATOR_NORMALIZACAO = 1.0 / Math.sqrt(10.0);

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

        @Override
        public String getNome() {
            return "16-QAM";
        }

        @Override
        public int getBitsPorSimbolo() {
            return 4;
        }

        @Override
        public double getEficienciaEspectral() {
            return 4.0;
        }
    }
}
