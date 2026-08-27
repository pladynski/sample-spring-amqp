# Sample Spring Boot AMQP Demo Project [![Twitter](https://img.shields.io/twitter/follow/piotr_minkowski.svg?style=social&logo=twitter&label=Follow%20Me)](https://twitter.com/piotr_minkowski)

[![CircleCI](https://circleci.com/gh/piomin/sample-spring-amqp.svg?style=svg)](https://circleci.com/gh/piomin/sample-spring-amqp)

[![SonarCloud](https://sonarcloud.io/images/project_badges/sonarcloud-black.svg)](https://sonarcloud.io/dashboard?id=piomin_sample-spring-amqp)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=piomin_sample-spring-amqp&metric=bugs)](https://sonarcloud.io/dashboard?id=piomin_sample-spring-amqp)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=piomin_sample-spring-amqp&metric=coverage)](https://sonarcloud.io/dashboard?id=piomin_sample-spring-amqp)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=piomin_sample-spring-amqp&metric=ncloc)](https://sonarcloud.io/dashboard?id=piomin_sample-spring-amqp)

In this project I'm demonstrating you the most interesting features of [Spring AMQP Project](https://spring.io/projects/spring-amqp) for building microservice-based architecture.

1. How to run and monitor RabbitMQ on Kubernetes and integrate it with Spring Boot app through Spring AMQP project: [RabbitMQ Monitoring on Kubernetes](https://piotrminkowski.com/2020/09/29/rabbitmq-monitoring-on-kubernetes/)
## Graftcode min-diff

Listener runs as a Graftcode host (`gg`) exposing `ListenerFacade` on WebSocket **19380** / HTTP **19381**.
Producer calls it remotely via `RuntimeBridge.webSocket` (`ws://localhost:19380/ws`) instead of RabbitTemplate.

```bash
./scripts/start-graft-listener.sh
./scripts/smoke-graft-min.sh
```
