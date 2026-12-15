# Exemplos HTTP

Base URL: `http://localhost:8080`

## Fluxo de cliente
```http
GET /produtos
GET /status
POST /credito
Content-Type: application/json
{"valor":10.00}
POST /pedidos
Content-Type: application/json
{"produtoId":4,"acucar":2}
GET /pedidos/1
POST /troco
```

## Operador
```http
POST /operador/login
Content-Type: application/json
{"usuario":"operador","senha":"troque-esta-senha"}
GET /operador/estoque
Authorization: Bearer dev-token-change-me
POST /operador/manutencao
Authorization: Bearer dev-token-change-me
Content-Type: application/json
{"entrar":true}
```
