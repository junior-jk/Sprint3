# language: pt

Funcionalidade: Testes de desempenho da plataforma LearnWorlds

  Scenario: Página inicial demora a carregar
    Given que acesso a URL principal da plataforma LearnWorlds
    When a pagina for carregada
    Then todos os elementos visuais devem aparecer em ate 3 segundos
    And não deve haver travamentos ou carregamento parcial

  Scenario: Navegação entre menus apresenta lentidão
    Given que estou na plataforma LearnWorlds
    When clico em um menu principal como "Home" ou "Courses"
    Then a nova página deve ser exibida em no máximo 3 segundos
    And os botões devem estar interativos imediatamente

  Scenario: Plataforma lenta no horário de pico
    Given que estou acessando a plataforma entre 18h e 22h
    When navego entre diferentes seções
    Then o tempo de resposta deve permanecer abaixo de 4 segundos
    And não deve ocorrer erro de timeout ou travamento de tela

  Scenario: Video aula demora para iniciar
    Given que estou em um curso da plataforma LearnWorlds
    When clico para assistir uma video aula
    Then o player deve iniciar o video em ate 2 segundos
    And o video deve ser reproduzido sem travar
