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