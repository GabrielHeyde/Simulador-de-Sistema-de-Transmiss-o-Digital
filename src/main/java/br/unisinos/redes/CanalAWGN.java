package br.unisinos.redes;

import br.unisinos.redes.ModulacaoDigital.SimboloComplexo;
import java.util.Random;

public class CanalAWGN {
    private final Random random;

    // Inicializa o gerador aleatório.
    public CanalAWGN(long semente) {
        this.random = new Random(semente);
    }

    // Adiciona ruído gaussiano branco conforme a SNR.
    public SimboloComplexo[] transmitir(SimboloComplexo[] sinalTransmitido, double snrDb) {
        double snrLinear = Math.pow(10.0, snrDb / 10.0);
        double desvioPadraoRuido = Math.sqrt(1.0 / (2.0 * snrLinear));

        SimboloComplexo[] sinalRecebido = new SimboloComplexo[sinalTransmitido.length];
        for (int i = 0; i < sinalTransmitido.length; i++) {
            double ruidoI = random.nextGaussian() * desvioPadraoRuido;
            double ruidoQ = random.nextGaussian() * desvioPadraoRuido;
            sinalRecebido[i] = new SimboloComplexo(
                    sinalTransmitido[i].getI() + ruidoI,
                    sinalTransmitido[i].getQ() + ruidoQ
            );
        }
        return sinalRecebido;
    }
}
