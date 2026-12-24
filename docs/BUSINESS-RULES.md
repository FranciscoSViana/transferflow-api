# Regras de negócio — TransferFlow

## 1. Objetivo

Permitir o agendamento de transferências financeiras
com cálculo automático de taxas.

A aplicação registra agendamentos, mas não executa
movimentações bancárias.

## 2. Regras de agendamento

| Código | Regra |
|---|---|
| RN001 | A conta de origem é obrigatória |
| RN002 | A conta de destino é obrigatória |
| RN003 | As contas possuem exatamente 10 dígitos |
| RN004 | Origem e destino devem ser diferentes |
| RN005 | O valor da transferência deve ser positivo |
| RN006 | O valor admite até duas casas decimais |
| RN007 | A data da transferência é obrigatória |
| RN008 | A transferência não pode possuir data passada |
| RN009 | A antecedência máxima é de 50 dias |
| RN010 | A taxa é calculada exclusivamente pelo backend |
| RN011 | A data de agendamento corresponde ao dia atual |
| RN012 | Agendamentos sem taxa aplicável são rejeitados |
| RN013 | A taxa calculada é armazenada historicamente |
| RN014 | A simulação não produz registros |
| RN015 | O extrato apresenta os agendamentos registrados |
| RN016 | O valor total corresponde ao valor mais a taxa |

As validações adicionais de contas numéricas,
contas diferentes, precisão monetária e datas
passadas são decisões complementares adotadas
para garantir consistência de negócio.

## 3. Faixas de cobrança

| Antecedência | Taxa fixa | Percentual |
|---|---:|---:|
| 0 dias | R$ 3,00 | 2,5% |
| 1 a 10 dias | R$ 12,00 | 0% |
| 11 a 20 dias | R$ 0,00 | 8,2% |
| 21 a 30 dias | R$ 0,00 | 6,9% |
| 31 a 40 dias | R$ 0,00 | 4,7% |
| 41 a 50 dias | R$ 0,00 | 1,7% |

Todos os limites são inclusivos.

A antecedência é calculada em dias corridos.

Não são aplicadas regras de dias úteis,
feriados ou calendário bancário.

## 4. Fórmula financeira

```text
taxa = taxa fixa + (valor da transferência × percentual)

valor total = valor da transferência + taxa
```

O cálculo utiliza BigDecimal.

O resultado da taxa possui duas casas decimais,
utilizando RoundingMode.HALF_UP.

## 5. Exemplos

### Transferência no mesmo dia

```text
Valor: R$ 1.000,00
Taxa fixa: R$ 3,00
Percentual: 2,5%

Taxa = 3,00 + (1.000,00 × 0,025)
Taxa = R$ 28,00

Total = R$ 1.028,00
```

### Transferência com 5 dias

```text
Valor: R$ 1.000,00
Taxa fixa: R$ 12,00
Percentual: 0%

Taxa = R$ 12,00
Total = R$ 1.012,00
```

### Transferência com 15 dias

```text
Valor: R$ 1.000,00
Taxa fixa: R$ 0,00
Percentual: 8,2%

Taxa = R$ 82,00
Total = R$ 1.082,00
```

### Transferência com 51 dias

```text
Não existe faixa de cobrança aplicável.

Resultado: agendamento rejeitado.
HTTP 422.
Código: FEE_NOT_APPLICABLE.
```

## 6. Limites e fronteiras

| Dias | Resultado para R$ 1.000,00 |
|---:|---:|
| -1 | Rejeitado |
| 0 | R$ 28,00 |
| 1 | R$ 12,00 |
| 10 | R$ 12,00 |
| 11 | R$ 82,00 |
| 20 | R$ 82,00 |
| 21 | R$ 69,00 |
| 30 | R$ 69,00 |
| 31 | R$ 47,00 |
| 40 | R$ 47,00 |
| 41 | R$ 17,00 |
| 50 | R$ 17,00 |
| 51 | Rejeitado |

## 7. Precisão financeira

Valor mínimo permitido:

R$ 0,01.

Valor máximo permitido:

R$ 99.999.999.999.999.999,99.

A precisão do valor da transferência corresponde
a DECIMAL(19,2).

O valor total é derivado e pode ultrapassar o
limite individual do valor da transferência.

### Arredondamento

Para uma transferência de R$ 1,00 no mesmo dia:

```text
Taxa = 3,00 + (1,00 × 0,025)
Taxa = 3,025
Taxa arredondada = R$ 3,03
```

### Taxa igual a zero

Uma taxa calculada pode resultar em R$ 0,00
após arredondamento.

Exemplo:

```text
Valor: R$ 0,01
Antecedência: 45 dias
Percentual: 1,7%

Taxa calculada: R$ 0,00017
Taxa arredondada: R$ 0,00
```

Esse cenário é válido.

Uma taxa aplicável arredondada para zero não
significa ausência de regra financeira.

## 8. Controle temporal

O fuso horário de negócio é America/Sao_Paulo.

A data de agendamento é determinada pelo backend.

A data não é recebida como parâmetro de criação.

A simulação e a criação utilizam o relógio
da aplicação.

Caso ocorra mudança de dia entre a simulação
e o cadastro, a taxa poderá ser recalculada
com uma antecedência diferente.

## 9. Integridade histórica

A taxa calculada durante o cadastro é persistida.

A consulta de um agendamento não deve recalcular
a taxa com base na data atual.

A restauração de um agendamento histórico deve
preservar seus valores originais.

## 10. Escopo excluído

Não fazem parte do desafio:

- Execução bancária real.
- Validação de saldo.
- Integração com instituições financeiras.
- Cancelamento de agendamentos.
- Reagendamento.
- Autenticação.
- Autorização.
- Conciliação financeira.
- Liquidação financeira.
- Processamento assíncrono.