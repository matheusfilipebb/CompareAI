# CompareAI - Fase 2

Aplicativo Android para avaliação comparativa multicritério por AHP-TOPSIS, desenvolvido na disciplina Programação para Dispositivos Móveis (FACOM32503), UFU/FACOM.

- Repositório: https://github.com/matheusfilipebb/CompareAI
- Base da Fase 1: `a758287003c057ddf6791f1c1476c8bd9bea8b5e`.
- Equipe: Arthur Flávio Gonçalves Araújo, Gustavo Antunes de Souza, Matheus Filipe Barcelos Balbino e Vitória de Bem Martins D’Abadia.

## 1. Estado do projeto

A Fase 2 inclui integração com o Firebase Cloud Firestore, imagens e créditos dos 16 produtos, validação de entradas, indicadores de consistência AHP e detalhamento dos resultados TOPSIS. O catálogo contém quatro categorias, cada uma com quatro alternativas e cinco critérios.

Em 10/12/2026, foram confirmados a execução no emulador Android API 37, a leitura do servidor Firestore, o carregamento das 16 imagens, os rankings nas quatro categorias, a operação com cache offline e a reconexão. Os nove testes unitários executados pelo Gradle foram aprovados. A avaliação de usabilidade com três participantes apresentou média geral de 4,6/5. Consulte [Testes e evidências](docs/TESTES.md) para resultados e limitações da validação.

## 2. Abrir e executar

1. Clone o repositório e abra a pasta que contém `settings.gradle.kts` no Android Studio.
2. Utilize o toolchain configurado no projeto: AGP 9.4.1, Kotlin 2.2.10, Gradle 9.6.0, SDK de compilação e target SDK 37. A configuração da Fase 2 define `minSdk = 24`, `versionCode = 2` e `versionName = 2.0`. A execução foi validada na API 37, não em toda a faixa de APIs suportadas.
3. Para usar o banco remoto do grupo, obtenha a configuração Android autorizada do projeto Firebase `compareai-97d84`. Coloque o arquivo `google-services.json` em `app/google-services.json`, com o pacote `br.ufu.facom.compareai`. O arquivo é ignorado pelo Git. Não é necessário utilizar uma chave privada administrativa para executar o aplicativo.
4. Sincronize o Gradle e selecione um dispositivo ou emulador compatível. Execute a configuração `app`.

No PowerShell, na raiz do projeto:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
```

O APK de depuração, após a geração bem-sucedida, estará em `app/build/outputs/apk/debug/app-debug.apk`. O relatório HTML dos testes unitários estará em `app/build/reports/tests/testDebugUnitTest/index.html`.

Sem `app/google-services.json`, a aplicação opera em modo JSON de demonstração, identificado na tela inicial. Com Firebase configurado, a fonte de dados é o Firestore; a leitura pode utilizar seu cache. Falhas remotas não são substituídas silenciosamente pelo catálogo JSON. O botão Atualizar catálogo realiza nova consulta. No Logcat, o filtro `CompareAI` permite consultar a quantidade e a origem dos dados.

## 3. Guia rápido de uso

1. Selecione uma das quatro categorias: Notebooks Corporativos, Smartphones Premium, Veículos Elétricos ou Provedores de Nuvem.
2. Consulte os produtos, seus atributos e a tela Detalhes, que apresenta a imagem ou logotipo, créditos e critérios de custo/benefício.
3. Acesse Ponderação AHP e ajuste as comparações par a par pela escala de Saaty. O aplicativo calcula os pesos, o autovalor máximo, o índice de consistência e a razão de consistência (RC). Se RC exceder 0,10, ajuste os julgamentos antes de prosseguir. O botão de restauração recupera a matriz inicial.
4. Revise ou altere os valores dos atributos na matriz de dados. Entradas inválidas bloqueiam o avanço; valores decimais com ponto ou vírgula são aceitos.
5. Confira o resumo e processe o TOPSIS. O ranking apresenta o vencedor, coeficientes de proximidade, distâncias às soluções ideais, gráfico comparativo e matriz normalizada ponderada.
6. Selecione Nova avaliação para iniciar outra comparação.

Os resultados dependem dos valores do catálogo e dos julgamentos informados, não constituindo recomendação universal de compra. Os dados de referência são utilizados para demonstração acadêmica; a comparabilidade de atributos de veículos híbridos e elétricos deve ser considerada na interpretação dos resultados.

## 4. Arquitetura

```mermaid
flowchart TD
  UI[Compose / Material 3] --> VM[DecisionViewModel / StateFlow]
  VM --> AHP[AhpEngine]
  VM --> TOPSIS[TopsisEngine]
  VM --> REP[DecisionRepository]
  REP --> SRC[CategoryDataSource]
  SRC --> REM[FirestoreDataSource]
  SRC --> LOC[LocalJsonDataSource - modo demonstração]
  REM --> CLOUD[Firestore: categories + cache]
```

A arquitetura MVVM separa interface, estado de apresentação, acesso a dados e cálculos matemáticos. A fonte de dados é selecionada por `CategorySourceFactory`. A consulta remota é assíncrona e utiliza o SDK do Firestore e corrotinas Kotlin. A biblioteca Coil carrega imagens por URL, inclusive SVG. A aplicação apresenta estados de carregamento e erro, a origem do catálogo e opção de atualização. Os motores AHP e TOPSIS executam os cálculos localmente; o Firestore fornece os dados do catálogo. Room, Retrofit e frameworks adicionais de injeção de dependência não foram necessários para a solução adotada.

## 5. Administração do catálogo Firebase

O projeto do grupo já está configurado e os quatro documentos foram importados em 10/12/2026. Os procedimentos a seguir são destinados à manutenção ou à reprodução em outro projeto, não são necessários para o uso normal do aplicativo.

### 5.1. Configuração de um novo projeto

1. Acesse https://console.firebase.google.com/ e registre um aplicativo Android com o pacote `br.ufu.facom.compareai`.
2. Baixe a configuração Android e coloque-a em `app/google-services.json`.
3. Crie o banco Firestore padrão e publique as regras de `firestore.rules` pela aba Regras do console ou, com Firebase CLI configurada, por `firebase deploy --only firestore:rules --project SEU_PROJECT_ID`.

As regras permitem leitura pública dos documentos de `categories`, bloqueiam escrita por clientes e bloqueiam os demais caminhos. O catálogo é composto de dados de produtos, sem dados pessoais. A administração deve ser feita por contas autorizadas.

### 5.2. Carga inicial

O script `scripts/seed_firestore.py` utiliza o catálogo JSON em `app/src/main/assets/`, `scripts/image_urls.json` e `scripts/image_credits.json`. Cada linha da matriz AHP é convertida em um mapa `{row: [...]}` para evitar arrays diretamente aninhados. São gravados quatro documentos na coleção `categories`.

**A carga real sobrescreve os documentos de mesmo ID.** Não execute a importação no projeto existente sem necessidade e sem confirmar o catálogo de origem.

```powershell
py -m pip install -r scripts/requirements.txt
py scripts/seed_firestore.py --project SEU_PROJECT_ID --dry-run
```

Para a carga real, use credenciais administrativas autorizadas (ADC ou chave temporária guardada fora do repositório):

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS="C:\caminho\privado\service-account.json"
py scripts/seed_firestore.py --project SEU_PROJECT_ID
Remove-Item Env:\GOOGLE_APPLICATION_CREDENTIALS
```

Confira os quatro documentos no console. Revogue a chave temporária após o uso, quando não for mais necessária, e exclua sua cópia local. Nunca inclua chaves privadas em GitHub, Teams ou outros canais de compartilhamento.

### 5.3. Atualização de imagens

O catálogo referencia imagens externas com os campos `imageUrl`, `imageCredit` e `imageSourceUrl`. Os endereços que falharam no emulador foram corrigidos e as 16 imagens foram validadas na sessão de testes. Links externos podem mudar ou deixar de funcionar. Créditos não equivalem a autorização para redistribuir arquivos de terceiros; consulte as condições de uso nas fontes indicadas.

Após alterar imagens no Firestore, use Atualizar catálogo no aplicativo. Para preservar as correções nos quatro arquivos JSON locais, execute:

```powershell
py scripts/sync_firestore_images.py --project compareai-97d84
```

O script lê o catálogo público e atualiza as referências locais sem gravar no Firestore. A sincronização dos 16 produtos foi confirmada em 10/12/2026.

## 6. Documentação complementar

- [Testes e evidências](docs/TESTES.md)
- [Resultados de referência dos motores matemáticos](docs/resultados-motores.txt)
- [Catálogo no formato Firestore](docs/catalogo-firestore.json)
- [Regras de segurança](firestore.rules)

## 7. Referências técnicas

- Android Developers: https://developer.android.com/jetpack/compose
- Kotlin: https://kotlinlang.org/docs/home.html
- Cloud Firestore: https://firebase.google.com/docs/firestore
- Coil: https://coil-kt.github.io/coil/
