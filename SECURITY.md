# Política de Segurança — BitHz

## Versões suportadas

| Versão | Suporte a correções de segurança |
| :--- | :--- |
| `0.0.2` (branch `main` / release mais recente) | Sim |
| Builds antigos não publicados | Não |

## Como relatar uma vulnerabilidade

Não abra uma Issue pública para falhas de segurança, exposição de tokens/sessões ou problemas de assinatura do APK.

Reporte em privado pelo **GitHub Security Advisories** do repositório:
https://github.com/evrtzz7/BitHz/security/advisories/new

Inclua, se possível:
- Descrição clara do problema e impacto.
- Passos para reproduzir.
- Versão do APK (`versionName` / `versionCode`) e versão do Android.
- Prova de conceito mínima, sem enviar cookies, tokens, senhas ou dados pessoais.

## Escopo de segurança do projeto

- Proteção de credenciais e sessões locais do usuário (nunca registrar cookies ou tokens em logs públicos).
- Segurança de chamadas de rede, downloads e reprodução de mídia de fontes externas.
- Integridade do pipeline de build e assinatura (nenhuma keystore, senha ou token deve ser commitado no repositório).
