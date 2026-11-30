# Simulador de Sistema de Transmissão Digital

**Disciplina:** Redes de Computadores: Internetworking, Roteamento e Transmissão — Universidade do Vale do Rio dos Sinos (UNISINOS)

**Professor:** Cristiano Bonato Both

**Semestre:** 2026/2

## 1. Visão Geral do Projeto

Este projeto implementa um simulador completo de comunicação digital de ponta a ponta desenvolvido em **Java 17** sob o paradigma de **Orientação a Objetos**. O sistema modela todo o pipeline de transmissão e recepção de dados digitais sobre um canal ruidoso, permitindo avaliar o impacto combinado das técnicas de **codificação de canal** e **modulação digital** sobre a **Taxa de Erro de Bits (BER)** e a **Eficiência Espectral** ($\text{bits/s/Hz}$).

O fluxo completo executado pelo simulador segue as etapas abaixo:

```
Mensagem ASCII ──▶ Conversão Binária ──▶ Codificação de Canal ──▶ Modulação Digital
                                                                          │
                                                                          ▼
Mensagem Recuperada ◀── Decodificação ◀── Demodulação Digital ◀── Canal Ruidoso (AWGN)

```

## 2. Arquitetura e Funcionamento do Sistema

O código-fonte está organizado no pacote `br.unisinos.redes` e dividido em 6 classes principais, estruturadas por responsabilidade e aplicando o padrão de projeto *Strategy* para permitir a combinação dinâmica entre codificadores e moduladores:

* **`Main.java`**: Ponto de entrada da aplicação. Gera a carga de dados de teste ($204.776\text{ bits}$ por ponto de $SNR$), define os cenários experimentais combinando 3 técnicas de codificação de canal com 3 esquemas de modulação digital ao longo de uma faixa de $SNR$ de $0\text{ dB}$ a $16\text{ dB}$ (passo de $2\text{ dB}$), e aciona a exportação dos relatórios.

* **`SimuladorTransmissao.java`**: Orquestra o enlace de comunicação completo. Encapsula:

  * **`ConversorAscii`**: Converte a mensagem original em cadeia de bits (8 bits por caractere no padrão `US-ASCII`) utilizando deslocamento bit a bit, e reconstrói o texto no receptor.

  * **`ResultadoSimulacao`**: Objeto de transferência de dados que armazena os indicadores de cada execução (total de bits, bits errados, BER, eficiência espectral efetiva e total de símbolos transmitidos).

* **`CodificacaoCanal.java`**: Define a interface de codificação de linha e reúne suas três implementações:

  * **`SemCodificacao` (NRZ)**: Mantém os bits originais sem adição de redundância ($\text{taxa } R = 1{,}0$).

  * **`CodificadorManchester`**: Mapeia cada bit em uma transição de 2 elementos de sinal (`0` $\rightarrow$ `01`, `1` $\rightarrow$ `10`), garantindo sincronismo de relógio ao custo de dobrar a largura de banda ocupada ($\text{taxa } R = 0{,}5$).

  * **`CodificadorAMI` (Bipolar)**: Representa o bit `0` como ausência de pulso (`00`) e alterna a polaridade dos pulsos para o bit `1` (`01` e `10`), eliminando a componente DC do sinal ($\text{taxa } R = 0{,}5$).

* **`ModulacaoDigital.java`**: Define a representação de símbolos no plano complexo (**`SimboloComplexo`** com componentes em fase $I$ e quadratura $Q$) e os três moduladores normalizados para energia média de símbolo unitária ($E_s = 1$):

  * **`ModuladorBPSK`**: Modulação binária por chaveamento de fase ($1\text{ bit/símbolo}$, constelação $\{-1, +1\}$).

  * **`ModuladorQPSK`**: Modulação em quadratura ($2\text{ bits/símbolo}$, fator de normalização $1/\sqrt{2}$).

  * **`Modulador16QAM`**: Modulação em amplitude e quadratura de 16 estados ($4\text{ bits/símbolo}$ com mapeamento Gray por eixo, fator de normalização $1/\sqrt{10}$).

* **`CanalAWGN.java`**: Simula o meio físico com Ruído Gaussiano Branco Aditivo (*Additive White Gaussian Noise*). Converte a relação sinal-ruído de decibéis para escala linear ($\text{SNR}_{\text{linear}} = 10^{\text{SNR}_{\text{dB}}/10}$), calcula o desvio padrão $\sigma = \sqrt{1 / (2 \cdot \text{SNR}_{\text{linear}})}$ e adiciona amostras gaussianas independentes nos eixos $I$ e $Q$. Utiliza semente fixa (`42L`) para garantir reprodutibilidade dos experimentos.

* **`GeradorRelatorio.java`**: Gera automaticamente na pasta `output/` os arquivos de saída da simulação: tabela detalhada em `.csv`, log consolidado em `.txt` e gráficos `.png` utilizando a biblioteca **JFreeChart**.

## 3. Como Executar o Projeto

### Pré-requisitos

* **Java Development Kit (JDK) 17** ou superior.

* **Apache Maven 3.8+** (ou uma IDE com suporte integrado ao Maven, como VS Code com *Extension Pack for Java*, IntelliJ IDEA ou Eclipse).

### Passo a Passo pelo Terminal

1. **Clone este repositório e acesse a pasta raiz:**

   ```
   git clone https://github.com/GabrielHeyde/Simulador-de-Sistema-de-Transmiss-o-Digital.git
   cd simulador-transmissao-digital
   
   ```

2. **Compile e execute a simulação via Maven:**

   ```
   mvn compile exec:java -Dexec.mainClass="br.unisinos.redes.Main"
   
   ```

   *(Na primeira execução, o Maven fará o download automático da dependência `jfreechart-1.5.4`).*

3. **Verifique os arquivos gerados:**
   Ao finalizar, os logs no terminal confirmarão a geração de 5 arquivos dentro do diretório `output/`:

   * `output/resultados_simulacao.csv`

   * `output/log_execucao.txt`

   * `output/grafico_ber_modulacoes.png`

   * `output/grafico_ber_geral.png`

   * `output/grafico_eficiencia_espectral.png`

## 4. Análise dos Resultados e Gráficos

Os experimentos foram conduzidos transmitindo uma carga de $204.776\text{ bits}$ ($25.597\text{ caracteres ASCII}$) para cada combinação de codificação, modulação e nível de $SNR$ ($0\text{ dB}$ a $16\text{ dB}$), totalizando $81$ cenários simulados (registrados integralmente em [`output/log_execucao.txt`](output/log_execucao.txt) e [`output/resultados_simulacao.csv`](output/resultados_simulacao.csv)).

### 4.1. Desempenho das Modulações Digitais (Sem Codificação)

O gráfico acima isola o comportamento das três técnicas de modulação digital sobre o canal AWGN sem codificação de canal:

* **BPSK (**$1\text{ bit/símbolo}$**):** Apresenta a maior imunidade ao ruído entre as modulações avaliadas. Como os dois pontos da constelação estão separados pela maior distância euclidiana possível ($d = 2{,}0$), a taxa de erro cai rapidamente de $7{,}82 \times 10^{-2}$ em $0\text{ dB}$ para $9{,}77 \times 10^{-6}$ em $10\text{ dB}$, atingindo **zero erros** ($\text{BER} = 0$, representado no piso visual de $10^{-6}$ na escala logarítmica) a partir de $12\text{ dB}$.

* **QPSK (**$2\text{ bits/símbolo}$**):** Dobra a capacidade de transmissão mantendo a mesma energia média por símbolo ($E_s = 1$), o que reduz a distância entre símbolos adjacentes por um fator de $\sqrt{2}$. Na prática, isso desloca a curva de desempenho em aproximadamente $3\text{ dB}$ para a direita em relação ao BPSK, zerando os erros de transmissão apenas a partir de $14\text{ dB}$ ($\text{BER} = 2{,}93 \times 10^{-5}$ em $12\text{ dB}$).

* **16-QAM (**$4\text{ bits/símbolo}$**):** Agrupa $4\text{ bits}$ por símbolo em uma constelação densa de 16 pontos. A menor distância mínima entre pontos vizinhos torna o sistema consideravelmente mais sensível ao ruído gaussiano: em $0\text{ dB}$ a BER chega a $2{,}88 \times 10^{-1}$ ($28{,}8\%$ dos bits corrompidos) e, mesmo em $16\text{ dB}$, ainda registra $\text{BER} = 1{,}81 \times 10^{-3}$ ($371\text{ erros}$).

### 4.2. Impacto da Codificação de Canal na Taxa de Erro de Bits (BER)

Ao combinar as técnicas de codificação de canal (**Manchester** e **AMI Bipolar**) com as modulações, observam-se dois comportamentos distintos em relação ao sinal não codificado (NRZ):

* **Comportamento do Código Manchester:** Apresenta uma leve redução na BER em todas as modulações quando comparado ao NRZ puro (por exemplo, no `16-QAM` a $16\text{ dB}$, a BER reduz de $1{,}81 \times 10^{-3}$ para $1{,}10 \times 10^{-3}$; no `BPSK` a $10\text{ dB}$, cai de $9{,}77 \times 10^{-6}$ para $4{,}88 \times 10^{-6}$). Isso ocorre porque cada bit é mapeado em um par de bits complementares (`01` ou `10`); quando o ruído corrompe apenas um dos elementos gerando combinações inválidas (`00` ou `11`), o decodificador decide pelo bit `0`, acertando estatisticamente metade das falhas simples.

* **Comportamento do Código AMI Bipolar:** Apresenta uma BER ligeiramente superior ao NRZ em regimes de $SNR$ baixo e intermediário (por exemplo, no `QPSK` a $8\text{ dB}$, a BER sobe de $5{,}87 \times 10^{-3}$ no NRZ para $9{,}41 \times 10^{-3}$ no AMI). Como o bit `0` é representado pelo par `00` e o bit `1` por `01` ou `10`, qualquer inversão isolada causada pelo ruído em um bit `0` transforma o par em `01` ou `10`, sendo interpretada pelo receptor como um falso bit `1`.

### 4.3. Compromisso entre Eficiência Espectral e Robustez

A tabela consolidada abaixo resume o compromisso (*trade-off*) fundamental observado entre eficiência espectral efetiva ($\eta = R \cdot \log_2 M$) e a relação sinal-ruído mínima necessária para atingir $\text{BER} < 10^{-4}$:

| Esquema (Codificação + Modulação) | Taxa de Código ($R$) | Bits por Símbolo ($\log_2 M$) | Eficiência Espectral ($\text{bits/s/Hz}$) | Símbolos Transmitidos | SNR para $\text{BER} < 10^{-4}$ | 
| ----- | ----- | ----- | ----- | ----- | ----- | 
| **Sem Codificação (NRZ) + BPSK** | $1{,}0$ | $1$ | $1{,}00$ | $204.776$ | $\approx 10\text{ dB}$ | 
| **Sem Codificação (NRZ) + QPSK** | $1{,}0$ | $2$ | $2{,}00$ | $102.388$ | $\approx 12\text{ dB}$ | 
| **Sem Codificação (NRZ) + 16-QAM** | $1{,}0$ | $4$ | $4{,}00$ | $51.194$ | $> 16\text{ dB}$ | 
| **Manchester + BPSK** | $0{,}5$ | $1$ | $0{,}50$ | $409.552$ | $\approx 10\text{ dB}$ | 
| **Manchester + QPSK** | $0{,}5$ | $2$ | $1{,}00$ | $204.776$ | $\approx 12\text{ dB}$ | 
| **Manchester + 16-QAM** | $0{,}5$ | $4$ | $2{,}00$ | $102.388$ | $> 16\text{ dB}$ | 
| **AMI Bipolar + BPSK** | $0{,}5$ | $1$ | $0{,}50$ | $409.552$ | $\approx 10\text{ dB}$ | 
| **AMI Bipolar + QPSK** | $0{,}5$ | $2$ | $1{,}00$ | $204.776$ | $\approx 12\text{ dB}$ | 
| **AMI Bipolar + 16-QAM** | $0{,}5$ | $4$ | $2{,}00$ | $102.388$ | $> 16\text{ dB}$ | 

#### Principais Conclusões Técnicas

1. **Penalidade Espectral da Codificação de Linha:** Como tanto **Manchester** quanto **AMI Bipolar** dobram a quantidade de bits transmitidos no canal ($409.552\text{ bits}$ codificados para $204.776\text{ bits}$ úteis), a eficiência espectral efetiva cai pela metade em todos os cenários. Por exemplo, `Manchester + 16-QAM` possui a mesma eficiência espectral de `NRZ + QPSK` ($2{,}00\text{ bits/s/Hz}$), porém exige uma $SNR$ muito maior para operar sem erros.

2. **Escolha do Esquema Adequado ao Canal:** Em enlaces com baixa relação sinal-ruído ($SNR < 10\text{ dB}$), esquemas robustos como **BPSK** são indispensáveis para garantir a integridade da mensagem ASCII sem retranmissões. Em contrapartida, canais com alta relação sinal-ruído ($SNR > 16\text{ dB}$) permitem o uso de **16-QAM**, quadruplicando a taxa de transferência na mesma faixa de frequência.