# Testes e evidências - Fase 2

## 1. Ambiente e escopo

Validação realizada em 10/12/2026 no Android Studio, em Windows, com emulador Medium Phone API 37. O aplicativo foi compilado, instalado e executado com o projeto Firebase `compareai-97d84`. A coleção `categories` contém quatro documentos, com 16 alternativas no total. A validação abaixo distingue resultados observados, verificações preliminares e cenários não comprovados.

## 2. Testes unitários automatizados

Comando executado na raiz do projeto:

```powershell
.\gradlew.bat :app:testDebugUnitTest --console=plain
```

Resultado: `BUILD SUCCESSFUL in 32s`. O relatório HTML do Gradle 9.6.0 registrou 9 testes, 0 falhas, 0 ignorados, duração de 5,852 s e taxa de sucesso de 100%.

| Classe | Testes | Falhas | Ignorados |
|---|---:|---:|---:|
| AhpEngineTest | 2 | 0 | 0 |
| DecisionValidationTest | 6 | 0 | 0 |
| TopsisEngineTest | 1 | 0 | 0 |
| Total | 9 | 0 | 0 |

A suíte contempla soma e distribuição dos pesos AHP, consistência, rejeição de matriz inválida ou inconsistente, rejeição de entradas nulas, não finitas ou negativas, ausência de critérios, ordenação TOPSIS, tratamento de critério de custo e empate entre alternativas idênticas.

Evidência: relatório gerado em `app/build/reports/tests/testDebugUnitTest/index.html` e captura do relatório de 10/12/2026. A taxa de 100% refere-se aos nove testes executados, não à cobertura integral do código.

## 3. Testes funcionais e de integração

| Caso | Resultado esperado | Resultado observado | Situação |
|---|---|---|---|
| Catálogo remoto | Quatro categorias e identificação do servidor | Quatro categorias no Firestore e no aplicativo; fonte Firestore (servidor) | Aprovado |
| Atualizar catálogo | Exibir alterações remotas após nova consulta | URLs corrigidas no Firestore passaram a carregar no aplicativo | Aprovado |
| Detalhes | Exibir imagem ou logotipo, atributos e crédito | Imagens dos 16 produtos validadas após correções de URLs, conforme conferência do grupo | Aprovado |
| AHP consistente | RC até 0,10, pesos, autovalor máximo e IC; avanço permitido | Notebooks: RC 0,0074, autovalor máximo 5,0331 e IC 0,0083 | Aprovado |
| AHP inconsistente | RC superior a 0,10; aviso e avanço bloqueado | Alteração de 3 para 1/9 na primeira comparação: RC 0,3944, autovalor máximo 6,7669 e IC 0,4417; botão desabilitado | Aprovado |
| Entrada vazia | Mensagem de erro e bloqueio | Campo preço vazio: Valor inválido e avanço desabilitado | Aprovado |
| Entrada negativa | Mensagem de erro e bloqueio | Preço -100: Valor inválido e avanço desabilitado | Aprovado |
| Decimal com vírgula | Aceitar valor válido | 14500,50 aceito; avanço habilitado | Aprovado |
| Decimal com ponto | Aceitar valor válido | 14500.50 aceito; avanço habilitado | Aprovado |
| TOPSIS | Ranking, gráfico, coeficientes, A+/A- e matriz ponderada | Resultados exibidos nas quatro categorias | Aprovado |
| Offline com cache | Catálogo previamente carregado disponível | Modo avião ativo; fonte Firestore (cache offline) | Aprovado |
| Avaliação offline | Calcular ranking sem conexão | Ranking dos notebooks idêntico ao obtido online | Aprovado |
| Reconexão | Retomar consulta remota | Fonte Firestore (servidor) após restabelecer a conexão | Aprovado |
| Sem rede e sem cache | Informar indisponibilidade e permitir nova tentativa | Não houve registro específico deste cenário | Não comprovado |
| Retorno do ranking ao resumo | Preservar avaliação anterior | Não houve registro específico deste percurso | Não comprovado |
| Nova avaliação | Retornar às categorias | Tela inicial acessada novamente entre avaliações; acionamento específico do botão não registrado | Parcialmente documentado |
| Compatibilidade | Executar em dispositivos compatíveis com minSdk 24 | Execução confirmada na API 37; demais APIs não verificadas | Parcial |

Evidências: capturas do console Firebase, das telas de categorias, detalhes, ponderação AHP, matriz de dados, resumo, ranking e cache offline obtidas na sessão de validação. A documentação registra os resultados efetivamente observados, sem atribuir aprovação a cenários não executados ou não registrados.

## 4. Resultados matemáticos

Os coeficientes abaixo foram exibidos no aplicativo em 10/12/2026, utilizando as configurações das avaliações realizadas. Os vencedores e coeficientes arredondados coincidem com a verificação JVM de referência em `resultados-motores.txt`.

| Categoria | 1º lugar | CC | 2º lugar | CC | 3º lugar | CC | 4º lugar | CC |
|---|---|---:|---|---:|---|---:|---|---:|
| Notebooks | B - MacBook Pro 14 M3 | 0,7033 | A - ThinkPad P16 G2 | 0,3835 | C - Dell Vostro 5630 | 0,3438 | D - ASUS TUF Gaming A15 | 0,3425 |
| Smartphones | C - Poco F6 Pro | 0,7497 | D - ASUS ROG Phone 8 Pro | 0,5211 | A - Galaxy S24 Ultra | 0,3750 | B - iPhone 15 Pro Max | 0,2188 |
| Veículos | C - Corolla Cross HEV | 0,8662 | B - Volvo EX30 | 0,3958 | A - BYD Seal | 0,3719 | D - GWM Ora 03 GT | 0,2497 |
| Nuvem | A - AWS | 0,6917 | C - GCP | 0,6792 | B - Azure | 0,4588 | D - OCI | 0,3083 |

### Comparação online e offline - Notebooks

| Alternativa | Online | Offline |
|---|---:|---:|
| B | 0,7033 | 0,7033 |
| A | 0,3835 | 0,3835 |
| C | 0,3438 | 0,3438 |
| D | 0,3425 | 0,3425 |

A igualdade dos resultados observados confirma a reprodução da avaliação com o catálogo previamente armazenado no cache. Não implica funcionamento offline no primeiro acesso nem disponibilidade offline de todas as imagens externas.

## 5. Testes de usabilidade

Avaliação com três participantes e escala de 1 a 5, em que 1 representa a menor avaliação e 5 a maior. O roteiro proposto abrange seleção de categoria, consulta de detalhes, ponderação de critérios, revisão de atributos, geração e interpretação do ranking.

| Questão | Média informada |
|---|---:|
| A interface é intuitiva? | 5,0 |
| A navegação entre as telas é fácil? | 5,0 |
| A definição dos pesos dos critérios é compreensível? | 4,0 |
| O resultado final é apresentado com clareza? | 5,0 |
| Qual sua satisfação geral com o aplicativo? | 4,0 |
| Média geral das cinco questões | 4,6 |

A média geral corresponde a 92% da pontuação máxima da escala. Os participantes sugeriram aprimorar a parte visual do aplicativo. Os resultados indicam avaliação favorável da interface, navegação e clareza dos resultados, com oportunidades de aprimoramento na apresentação visual e na compreensão da ponderação. Foram fornecidas apenas médias agregadas, sem respostas individuais, tempos ou taxa de conclusão de tarefas. A amostra reduzida limita a generalização dos resultados.

## 6. Verificação preliminar dos motores JVM

Antes da validação Android, foram realizadas verificações isoladas dos modelos e motores matemáticos com Kotlin/JVM 1.9.0, incluindo pesos, consistência, ordenação, coeficientes, entradas inválidas e critério de custo. A simulação de carga verificou quatro documentos, 16 produtos e matrizes representadas por mapas `row`.

Para reproduzir a verificação isolada em Linux/macOS com Kotlin e Java instalados:

```bash
kotlinc app/src/main/java/br/ufu/facom/compareai/data/model/*.kt app/src/main/java/br/ufu/facom/compareai/domain/engine/*.kt scripts/EngineChecks.kt -include-runtime -d engine-checks.jar
java -jar engine-checks.jar
```

Esses resultados são complementares aos nove testes unitários Gradle e aos testes manuais Android. O arquivo `resultados-motores.txt` preserva os valores de referência com maior precisão.

## 7. Limitações e observações

- Os resultados matemáticos validam o processamento dos dados utilizados, não a exatidão comercial das especificações do catálogo. A comparação de veículos híbridos e elétricos exige cuidado com critérios como autonomia exclusivamente elétrica e recarga rápida.
- A disponibilidade das imagens externas depende de seus servidores de origem.
- A execução em APIs diferentes da 37, o primeiro acesso offline sem cache e percursos de navegação sem evidência específica não foram classificados como totalmente validados.
