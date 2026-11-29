# Clientes e contatos

O cadastro de cliente aceita pessoa física e pessoa jurídica. Use **Nome / razão social**, **CPF / CNPJ**, e-mail, telefone com DDD e situação. O campo de documento ajusta a máscara conforme a quantidade de dígitos.

CPF numérico deve ter 11 dígitos e CNPJ numérico 14, com ou sem a pontuação usual. A validação desta versão confere formato/tamanho; não calcula os dígitos verificadores nem consulta Receita Federal. A API também valida os dados e verifica duplicidade. Digitar o mesmo documento com outra pontuação não permite cadastrar outro cliente.

Os clientes existentes continuam disponíveis, assim como seus contratos. Para preservar a compatibilidade, o campo JSON e a coluna do banco ainda se chamam `cnpj`, mesmo para um CPF. Novos documentos são armazenados sem pontuação; documentos antigos não são regravados em lote. Não é necessário apagar o banco ou executar uma migração para usar essa versão. Atualize backend e desktop juntos.

## Encontrar clientes

A página abre em **Cartões**, com nome, identificação de pessoa física/jurídica, documento, e-mail, telefone e situação. Os resumos mostram o total de clientes, ativos e pessoas físicas da lista carregada.

A busca aceita nome, documento, e-mail ou números do telefone. Use a ordenação para nome crescente/decrescente, documento ou ativos primeiro. A paginação continua com dez registros por página. Quem preferir a apresentação tabular pode selecionar **Tabela**; ela usa os mesmos dados e filtros.

ADM pode cadastrar, editar, ativar/desativar e excluir, respeitando vínculos existentes. USER consulta os clientes e seus contatos. A API mantém a verificação de permissões; trocar a apresentação não concede acesso administrativo.

## Abrir WhatsApp

Clique no telefone/WhatsApp do cartão ou no telefone da tabela para abrir a conversa no navegador/aplicativo configurado. O link usa `https://wa.me/` com o número em formato internacional, conforme a [documentação oficial do WhatsApp](https://faq.whatsapp.com/5913398998672934).

Telefones brasileiros com DDD recebem o código 55. Um número já salvo com `+55`, em formato compatível, mantém o código sem duplicá-lo. Telefone incompleto ou inválido deixa o link indisponível. A existência de uma conta WhatsApp naquele número depende do próprio serviço e não é verificada antecipadamente pelo GVS.

Ao clicar, o número é encaminhado ao WhatsApp para abrir a conversa. **O GVS não envia mensagens**: escreva e confirme o envio no WhatsApp. Se não houver navegador disponível, o sistema apresenta orientação para abrir manualmente.

## Aparência

Menu, indicadores, botões e listagens usam a mesma linguagem visual de painéis arredondados e espaçamento, inspirada na referência do segundo semestre. Os cartões são exclusivos da página de clientes; as demais listagens conservam sua organização tabular com estilo atualizado. Temas claro/escuro, ampliação da fonte, alto contraste e navegação por teclado continuam disponíveis; consulte [acessibilidade visual](ACESSIBILIDADE.md).
