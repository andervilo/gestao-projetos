# Gestão de Portfólio de Projetos

Sistema backend em Spring Boot desenvolvido para gerenciar o ciclo de vida e portfólio de projetos de uma empresa, operando com regras de negócio rígidas (cálculo de risco, transições de status condicionais, restrições por cargo).

## Sumário
- [Arquitetura e Tech Stack](#arquitetura-e-tech-stack)
- [Como Rodar o Projeto](#como-rodar-o-projeto)
- [Importar Collection do Postman](#importar-collection-do-postman)
- [Autenticação](#autenticação)
- [Documentação Swagger](#documentação-swagger)
- [Membros Mockados (API Externa)](#membros-mockados-api-externa)
- [Exemplos de Uso (cURL)](#exemplos-de-uso-curl)

---

## Arquitetura e Tech Stack
Esse projeto segue o design de **Arquitetura de Camadas Simples** (Controller, Service, Repository, Entity/DTO) e provê comunicação via chamadas HTTP (REST) usando os seguintes componentes:

- **Java 17** e **Spring Boot 3.4+**
- **Spring Data JPA** (com Hibernate e uso de `Specifications` para mapeamento dinâmico e `Pageable` para paginação nativa)
- **Banco de Dados:** PostgreSQL (container Docker) migrado por **Flyway**
- **Mapeamento Objeto:** MapStruct com Lombok
- **Integração Externa:** Spring Cloud OpenFeign
- **Segurança:** Spring Security (Basic Auth InMemory)
- **Documentação da API:** Springdoc OpenAPI (Swagger UI)

---

## Como Rodar o Projeto

Para conveniência de execução completa (Aplicação + Banco de Dados + API Externa Mockada), provemos um arquivo `docker-compose.yml`.

### Pré-requisitos
- Docker Engine e Docker Compose ativados na máquina.

### Passos
1. No terminal, navegue até a raiz do `backend` (onde o `docker-compose.yml` está).
2. Suba o ambiente compilando o .jar dinamicamente no Docker Stage e rodando os 3 contêineres juntos:

```bash
docker compose up -d --build
```
> Os 3 serviços levantados serão: `gestao-projetos-db` (Porta 5432), `gestao-projetos-wiremock` (Porta 8081) e `gestao-projetos-api` (Porta 8080).

---

## Importar Collection do Postman

Para facilitar ainda mais os testes exploratórios sem lidar com terminal, fornecemos uma Collection oficial pré-configurada para o Postman, já contendo: variáveis de ambiente (`baseUrl` = `http://localhost:8080`), Headers default, Auth Basic Native embutida, e Payload de corpo para todos os 13 cenários de CRUD e regra de negócio.

1. Baixe o arquivo localizado neste repositório em: `collection/Gestao_de_Projetos.postman_collection.json`.
2. Abra o seu Postman.
3. Clique em **Import** (canto superior esquerdo) e arraste o arquivo para dentro da área pontilhada.
4. A coleção "Gestão de Portfólio de Projetos" aparecerá na sua aba esquerda, pronta para envio!

---

## Autenticação

Todas as chamadas para a API (exceto a documentação do Swagger) são interceptadas pelo **Spring Security** exigindo Autenticação Básica (Basic Auth).

- **Usuário:** admin
- **Senha:** admin123

Os comandos cURL mais abaixo já contêm o atalho correspondente: `-u admin:admin123`.

---

## Documentação Swagger

A documentação interativa Open API 3 fica residente nativamente na aplicação Spring e pode ser acessada visualmente pelos navegadores em:
> **Acesse:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## Membros Mockados (API Externa)

Este sistema *não gerencia* dados sensíveis de pessoas. A funcionalidade consome uma API externa, que nestas configurações roda embutida em um servidor **WireMock** isolado. 

**Regras Aplicadas:**
- Só é possível associar a um projeto pessoas que pertençam à lista mockada.
- O campo `gerenteResponsavelId` ao CRIAR/ATUALIZAR um projeto exige alguém com atribuição `gerente`.
- O endpoint secundário de alocação de Membros `/membros` nos projetos exige alguém com atribuição `funcionario`. Alguém só pode assumir até 3 projetos ativos e o máximo da equipe são 10 membros.

Abaixo, a carteira referencial dos 15 usuários mapeados no WireMock para as baterias de teste base:

| ID | Nome | Atribuição válida no teste |
|---|---|---|
| **1** | Carlos Alberto Silva | `funcionario` |
| **2** | Ana Paula Oliveira | `funcionario` |
| **3** | Roberto Santos Lima | `funcionario` |
| **4** | Fernanda Costa Souza | `funcionario` |
| **5** | João Pedro Martins | **`gerente`** |
| **6** | Mariana Rodrigues | `funcionario` |
| **7** | Lucas Ferreira Alves | `funcionario` |
| **8** | Patricia Mendes | `diretor` *(Não pode gerir ou executar projeto)*|
| **9** | Thiago Nascimento | `funcionario` |
| **10**| Juliana Barbosa Pinto | `funcionario` |
| **11**| Ricardo Gomes Pereira | `funcionario` |
| **12**| Camila Araújo Dias | `funcionario` |
| **13**| Felipe Duarte Castro | `funcionario` |
| **14**| Beatriz Cardoso Nunes | **`gerente`** |
| **15**| André Vieira Rocha | `funcionario` |

---

## Exemplos de Uso (cURL)

Abaixo seguem os principais comandos para guiar o fluxo e testar manualmente as lógicas da Aplicação.

### 1. Criar um Projeto Novo (Sucesso - Gerente Válido ID 5)
```bash
curl -X POST http://localhost:8080/api/projetos \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Reforma Matriz", "dataInicio": "2026-05-01", "previsaoTermino": "2026-11-20", "orcamentoTotal": 200000.00, "descricao": "Retrofit do escritório de contabilidade", "gerenteResponsavelId": 5}'
```

### 1.1 Criar um Projeto Novo (Falha - Funcionário ID 1)
Retornará 400 Bad Request por regra de negócio.
```bash
curl -X POST http://localhost:8080/api/projetos \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Projeto Inválido", "dataInicio": "2026-05-01", "previsaoTermino": "2026-11-20", "orcamentoTotal": 200000.00, "gerenteResponsavelId": 1}'
```

---

### 2. Listar Projetos (Com Especificação e Paginação)
Permite Query Params: `nome` (LIKE parcial), `status`, `dataInicioDe`, `dataInicioAte`, `page`, `size`, `sort`.
```bash
# Busca dinâmica sem filtros
curl -X GET http://localhost:8080/api/projetos \
  -u admin:admin123

# Buscando apenas pela Palavra "Reforma"
curl -X GET "http://localhost:8080/api/projetos?nome=Reforma" \
  -u admin:admin123
```

---

### 3. Buscar Projeto por ID Detalhado
```bash
curl -X GET "http://localhost:8080/api/projetos/1" \
  -u admin:admin123
```

---

### 4. Transições de Status

#### 4.1 Avançar Status para Próxima Etapa
O Spring garante a escadinha lógica: `EM_ANALISE -> ANALISE_REALIZADA -> ANALISE_APROVADA -> INICIADO...`
```bash
curl -X PATCH http://localhost:8080/api/projetos/1/avancar \
  -u admin:admin123
```

#### 4.2 Forçar Cancelamento do Projeto
Gera estado Terminal com regra isolada.
```bash
curl -X PATCH http://localhost:8080/api/projetos/1/cancelar \
  -u admin:admin123
```

---

### 5. Edição e Exclusão

#### 5.1 Atualizar Corpo do Projeto
Somente PUT Integral suportado na raiz.
```bash
curl -X PUT http://localhost:8080/api/projetos/1 \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"nome": "Reforma Corrigida", "dataInicio": "2026-05-01", "previsaoTermino": "2026-11-20", "orcamentoTotal": 250000.00, "gerenteResponsavelId": 14}'
```

#### 5.2 Excluir Projeto
Falhará com status em 400 Bad Request caso a tarefa esteja como "INICIADO", "EM_ANDAMENTO" ou "ENCERRADO" por normas de auditoria e especificação.
```bash
curl -X DELETE http://localhost:8080/api/projetos/1 \
  -u admin:admin123
```

---

### 6. Alocações de Membros-Funcionários na Equipe

#### 6.1 Assinar Membro Associado ao Projeto 
Exige id do membro no Wiremock cuja propriedade `atribuicao` seja estritamente `funcionario`.
```bash
curl -X POST http://localhost:8080/api/projetos/1/membros \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"membroId": 2}'
```

#### 6.2 Recuperar Lista de Membros da Equipe 
```bash
curl -X GET http://localhost:8080/api/projetos/1/membros \
  -u admin:admin123
```

#### 6.3 Remover Membro da Equipe
```bash
# Sendo '1' o ID do projeto e '2' o ID do membro na plataforma externa.
curl -X DELETE http://localhost:8080/api/projetos/1/membros/2 \
  -u admin:admin123
```

---

### 7. Emitir Relatório Portfolio (Admin Dashboard)
Devolve integrações agrupadas por status, verbas e projeções numéricas em milissegundos operando agrupamentos baseados em lambda Streams do Java 21/17.
```bash
curl -X GET "http://localhost:8080/api/relatorios/portfolio" \
  -u admin:admin123
```
