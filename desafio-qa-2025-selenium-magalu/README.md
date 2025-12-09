# Desafio QA 2025 – Selenium + Cucumber + Page Objects (Magazine Luiza)

Projeto de automação web usando **Java + Selenium + Cucumber**, modelado em cima de um
fluxo simples de e-commerce no **Magazine Luiza**.

A ideia é demonstrar estrutura de projeto, uso de Page Objects, BDD com Cucumber
e como lidar com as limitações naturais de um ambiente público (login, telas intermediárias etc.).

---

## 1. Fluxo coberto

Cenário automatizado:

> **Buscar notebook e adicionar à sacola como visitante**

Passos do fluxo:

1. Abrir a página inicial do Magazine Luiza
2. Buscar pelo termo **"notebook"**
3. Abrir o primeiro resultado da lista
4. Clicar em **"Adicionar à sacola"**
5. Tratar a tela de garantia, se ela aparecer (clicando em **"Agora Não"**)
6. Validar que o usuário é redirecionado para a tela de **login da sacola**

Como o teste é feito com um usuário **não autenticado**, o comportamento esperado
é que, após adicionar o item à sacola, o site peça login/cadastro. Por isso,
a validação final é feita na tela de **Identificação** da sacola, e não dentro da sacola em si.

---

## 2. Stack e dependências

O projeto usa:

- **Java 11+**
- **Maven**
- **Selenium WebDriver 4**
- **WebDriverManager** (para baixar e gerenciar o ChromeDriver automaticamente)
- **Cucumber JVM** (Java + JUnit)
- **JUnit 4**

As dependências estão declaradas no `pom.xml`. Você não precisa baixar driver manualmente:
o WebDriverManager faz isso na primeira execução.

---

## 3. Estrutura do projeto

```text
desafio-qa-2025-selenium-magalu/
├─ pom.xml
└─ src
   └─ test
      ├─ java
      │  └─ br/com/desafioqa
      │     ├─ config
      │     │  └─ DriverFactory.java
      │     ├─ pages
      │     │  ├─ BasePage.java
      │     │  ├─ SearchResultsPage.java
      │     │  ├─ ProductPage.java
      │     │  └─ CartLoginPage.java
      │     ├─ steps
      │     │  └─ AddToCartSteps.java
      │     └─ runners
      │        └─ TestRunner.java
      └─ resources
         └─ features
            └─ add_to_cart.feature
```

### 3.1. `config/DriverFactory.java`

Responsável por:

- inicializar o `WebDriver` (Chrome) usando WebDriverManager;
- aplicar algumas opções básicas (ex.: maximizar janela);
- encerrar o driver ao final dos testes.

Usa um padrão simples de **singleton**: uma instância de `WebDriver` para todo o teste,
encerrada no `@After` dos steps.

### 3.2. `pages/BasePage.java`

Classe base para as páginas. Centraliza:

- acesso ao `WebDriver`;
- criação do `WebDriverWait` com timeout padrão de 15 segundos;
- métodos utilitários com **apenas XPath**:
  - `waitAndFind(By xpath)`
  - `click(By xpath)`
  - `type(By xpath, String text)`
  - `getText(By xpath)`

Todas as demais páginas herdam desta classe e trabalham só com `By.xpath(...)`
para localizar elementos.

### 3.3. `pages/SearchResultsPage.java`

Modela:

- Home + barra de busca;
- Tela de resultados de busca.

Principais pontos:

- `openHome()` abre diretamente a URL do Magalu.
- `search(String term)`:
  - localiza o campo de busca com um XPath flexível:
    `//input[contains(@placeholder,'Buscar') or @type='search' or contains(@aria-label,'Buscar')]`
  - envia o termo seguido de `ENTER`.
- `waitForResults(String term)`:
  - espera a URL conter `"busca"`;
  - espera o HTML da página conter o termo em minúsculas;
  - espera um elemento que contenha o texto “resultados para”.
- `openFirstResult(String term)`:
  - monta um XPath que procura o **primeiro link visível** cujo texto contenha o termo:
    ```java
    By firstResultLink = By.xpath("(//a[contains(translate(., '" + term.toUpperCase() + "', '" + term.toLowerCase() + "'), '" + term.toLowerCase() + "')])[1]");
    ```
  - clica nesse link para abrir a página de produto.

Esse XPath pode ser ajustado facilmente se o layout do Magalu mudar.

### 3.4. `pages/ProductPage.java`

Responsável pela página de produto.

- `getProductTitle()` lê o primeiro `<h1>` da página e retorna o texto.
- `addToCartHandlingWarranty()`:
  - clica no botão/link que contenha “Adicionar à sacola”:
    ```java
    private final By addToCartButton =
        By.xpath("(//button[contains(.,'Adicionar à sacola')] | //a[contains(.,'Adicionar à sacola')])[1]");
    ```
  - aguarda um pequeno intervalo (sleep simples, para não complicar o código);
  - verifica se a URL contém `/produto/seguros` (tela de garantia/proteção);
  - se estiver nessa tela, clica no botão “Agora Não”:
    ```java
    private final By warrantyNoButton = By.xpath("//button[contains(.,'Agora Não')]");
    ```

### 3.5. `pages/CartLoginPage.java`

Modela a tela de **Identificação** da sacola.

- `assertOnLoginPage()`:
  - espera a URL conter `sacola.magazineluiza.com.br/cliente/login`;
  - garante que existe algum elemento na página com o texto “Identificação”;
  - se algo disso falhar, o teste quebra.

### 3.6. `steps/AddToCartSteps.java`

Implementa os steps do Cucumber em inglês (`Given/When/Then`), com frases em português:

- `@Before` cria instâncias das páginas (usa o mesmo driver via `DriverFactory`).
- `@After` fecha o navegador ao final de cada cenário.

Steps:

- `Given que estou na página inicial do Magazine Luiza`  
  → `openHome()`
- `When busco pelo produto "notebook"`  
  → `search("notebook")` e `waitForResults("notebook")`
- `And abro o primeiro resultado da lista`  
  → `openFirstResult("notebook")` e captura o título do produto.
- `And adiciono o produto à sacola`  
  → `addToCartHandlingWarranty()`
- `Then devo ser direcionado para a tela de login da sacola`  
  → `assertOnLoginPage()`

O step de abertura do primeiro resultado está usando `"notebook"` diretamente,
mas você pode facilmente trocar para usar o parâmetro do step, se quiser flexibilidade maior.

### 3.7. `runners/TestRunner.java`

Runner do Cucumber com JUnit 4:

```java
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "br.com.desafioqa.steps",
        plugin = {
                "pretty",
                "html:target/cucumber-report.html"
        },
        monochrome = true
)
public class TestRunner {
}
```

- Aponta para as features em `src/test/resources/features`;
- Usa `br.com.desafioqa.steps` como pacote de glue;
- Gera um relatório HTML simples em `target/cucumber-report.html`.

### 3.8. `features/add_to_cart.feature`

```gherkin
Feature: Adicionar produto à sacola como usuário não autenticado

  Como visitante do site
  Quero buscar um produto e enviar para a sacola
  Para validar o fluxo básico de compra até a tela de login

  Scenario: Buscar notebook e adicionar à sacola
    Given que estou na página inicial do Magazine Luiza
    When busco pelo produto "notebook"
    And abro o primeiro resultado da lista
    And adiciono o produto à sacola
    Then devo ser direcionado para a tela de login da sacola
```

---

## 4. Requisitos para rodar

Você precisa ter instalado:

- **Java 11** ou superior
- **Maven**
- **Google Chrome** (versão atual)

Para conferir:

```bash
java -version
mvn -version
```

Se aparecerem as versões, está tudo certo.

O WebDriverManager baixa automaticamente a versão correta do ChromeDriver
na primeira execução, então não precisa configurar `PATH` nem driver na mão.

---

## 5. Como executar os testes

1. Clonar o projeto ou colocar a pasta em algum diretório local.
2. Na raiz do projeto (onde está o `pom.xml`), rodar:

```bash
mvn test
```

Isso irá:

- baixar todas as dependências;
- abrir o Chrome;
- executar o cenário definido em `add_to_cart.feature`;
- gerar um relatório HTML em `target/cucumber-report.html`.

Se quiser rodar em uma IDE (IntelliJ, Eclipse, VS Code com plugin Java):

- Importar o projeto como **Maven project**
- Abrir a classe `TestRunner`
- Rodar como **JUnit Test**

---

## 6. Limitações assumidas

- O teste roda como **visitante**, sem login.
- O fluxo sempre vai terminar na tela de **Identificação da sacola**, nunca dentro da sacola logada.
- Não há validação de valores, parcelas ou quantidade, apenas o fluxo de navegação.
- Os XPaths foram escritos para o layout atual do Magalu e podem precisar de ajustes
  caso o HTML mude (normal em sites de e-commerce grandes).

Em um ambiente corporativo real, com usuário de teste e massa controlada, os próximos passos seriam:

- adicionar login automático no início do cenário;
- validar o item efetivamente dentro da sacola (nome, preço, quantidade);
- cobrir cenários negativos (produto indisponível, erro de conexão, etc.).

---

## 7. Observações finais

O foco deste projeto é ser **simples de entender e rodar**, deixando claro:

- como estruturar um projeto Java + Selenium + Cucumber;
- como organizar Page Objects;
- como descrever o fluxo em Gherkin;
- como tratar um fluxo realista de e-commerce com as restrições de um ambiente público.

Se você quiser evoluir a partir daqui, dá para:

- parametrizar o termo de busca via variáveis de ambiente ou `@Examples` (Scenario Outline);
- adicionar mais cenários na mesma feature;
- separar Page Objects por módulo (ex.: LoginPage, CartPage, etc.).