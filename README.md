# Baozi Store

API REST feita para a disciplina de Desenvolvimento Web Back-End. A aplicação cadastra clientes e produtos de uma loja de pãezinhos chineses e registra pedidos com um cliente, um produto e a quantidade comprada.

O projeto usa Java 21, Spring Boot, Spring Data JPA e H2.

## Como rodar

Com o JDK 21 ou superior e o Maven instalados, execute na pasta do projeto:

```bash
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8080`. O H2 armazena os dados na pasta `data/`, criada na primeira execução, sem precisar instalar um servidor de banco de dados.

## Endpoints

| Método | Clientes | Produtos | Pedidos |
| --- | --- | --- | --- |
| POST | `/clientes` | `/produtos` | `/pedidos` |
| GET | `/clientes` | `/produtos` | `/pedidos` |
| GET | `/clientes/{id}` | `/produtos/{id}` | `/pedidos/{id}` |
| DELETE | `/clientes/{id}` | `/produtos/{id}` | `/pedidos/{id}` |

Para testar no Postman, cadastre um cliente e um produto antes de criar um pedido. Use os IDs retornados nos campos `clienteId` e `produtoId` do pedido.
