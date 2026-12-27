# 0002. Consultar Docker Engine API via Unix Domain Socket nativo do JDK

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
O backend precisa listar containers, estado, imagens e portas publicadas do Docker rodando no celular, montando `/var/run/docker.sock:ro`. Bibliotecas Java como `docker-java` trazem dezenas de dependências transitivas (Netty/HttpClient/Guava/Jackson extra), aumentando significativamente o tamanho da imagem e o uso de RAM no celular.

## Decisão
Implementar um cliente HTTP/1.1 minimalista em `DockerSocketService` usando **`java.net.UnixDomainSocketAddress`** e **`SocketChannel.open(StandardProtocolFamily.UNIX)`** nativos do JDK, com suporte a respostas `Content-Length` e `Transfer-Encoding: chunked`, reutilizando o `ObjectMapper` já fornecido pelo Quarkus.

## Consequências
- **Positivas:**
  - Zero dependências extras no `pom.xml`.
  - Baixíssimo consumo de memória e fácil manutenção (~170 linhas isoladas em uma única classe).
  - Compatível com Docker Engine API v1.41+ (incluindo Docker 29.x no Galaxy A10s).
- **Negativas / Trade-offs:**
  - Apenas operações HTTP simples (GET/JSON) estão implementadas; se no futuro precisarmos de streaming de logs ou exec interativo, será preciso expandir o protocolo ou reavaliar uma biblioteca dedicada.
