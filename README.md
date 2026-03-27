# EazyBank Microservices on Kubernetes

## Table of Contents

- [Overview](#overview)
- [Why I Built This Project](#why-i-built-this-project)
- [Goals](#goals)
- [Architecture](#architecture)
- [Core Components](#core-components)
- [Observability Stack](#observability-stack)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Request Flow](#request-flow)
- [Distributed Systems Concepts Demonstrated](#distributed-systems-concepts-demonstrated)
- [Running Locally](#running-locally)
- [Deploying to Kubernetes](#deploying-to-kubernetes)
- [Security](#security)
- [Configuration Management](#configuration-management)
- [What I Learned](#what-i-learned)
- [Future Improvements](#future-improvements)
- [License](#license)

## Overview

This project is a cloud-native banking platform built to demonstrate how a distributed system can be designed, deployed, secured, and observed using a modern microservices architecture.

It is based on multiple Spring Boot services that collaborate through synchronous APIs and asynchronous messaging. Around those services, the project adds the platform capabilities that a real distributed system needs: API gateway routing, centralized configuration, service discovery, event streaming, identity and access management, containerized deployment, and observability.

The repository also includes Kubernetes and Helm-based deployment assets so the system can be run as a complete environment instead of as isolated services.

From a portfolio perspective, this project highlights hands-on work across application development, platform integration, Kubernetes packaging, and operational visibility. It is meant to show not only that I can build microservices, but also that I understand the supporting infrastructure and runtime concerns that make distributed systems work in practice.

## Why I Built This Project

I made this project because I wanted to demo distributed systems and microservices in a practical, end-to-end way.

Instead of showing only independent REST services, I wanted a project that demonstrates the broader system concerns that appear in real platforms:

- how multiple services communicate with each other
- how configuration is managed across services
- how traffic is routed through an API gateway
- how asynchronous communication works with a message broker
- how authentication and authorization are handled centrally
- how a microservices system is deployed into Kubernetes
- how logs, metrics, and traces are collected to understand system behavior

The result is a project that is useful both as a learning exercise and as a portfolio project demonstrating microservices architecture, distributed systems thinking, Kubernetes deployment, and observability engineering.

## Goals

- Demonstrate a real microservices architecture instead of a monolith split into folders
- Show both synchronous and asynchronous service communication
- Package the platform for Kubernetes deployment with Helm
- Include centralized security, configuration, and discovery patterns
- Make the system observable with logs, metrics, traces, and service graphs
- Use a banking-style domain to keep the business context simple and familiar

## Architecture

At a high level, the system is organized into business services and platform services.

Business capabilities are split into separate services:

- `accounts`
- `cards`
- `loans`
- `message`

Platform capabilities support the distributed system:

- `configserver`
- `gatewayserver`
- Kafka
- Keycloak
- Kubernetes discovery
- Grafana, Prometheus, Loki, Tempo, and Alloy

### High-Level Flow

1. Client requests enter through `gatewayserver`.
2. The gateway routes requests to backend domain services.
3. Services read centralized runtime configuration through `configserver`.
4. Services discover each other through Kubernetes-based discovery.
5. Some workflows publish and consume events through Kafka.
6. Authentication and authorization are handled with Keycloak and JWTs.
7. Metrics, logs, and traces are collected for monitoring and debugging.

## Core Components

### `accounts`

Manages customer account data and acts as one of the main domain services. It also participates in cross-service workflows and can trigger downstream communication events.

### `cards`

Handles card-related banking operations as an independent service boundary.

### `loans`

Handles loan-related banking operations in its own bounded context.

### `message`

Consumes and processes asynchronous communication events. This service represents the event-driven side of the platform.

### `configserver`

Provides centralized configuration for the platform using Spring Cloud Config Server. In this project, it is configured to read configuration from a Git-backed repository.

### `gatewayserver`

Acts as the public entry point into the platform. It centralizes routing and serves as the main edge service in front of the business services.

## Observability Stack

This project includes a full observability layer so the behavior of the distributed system can be demonstrated, not just the code.

### Grafana

Used for dashboards and visualization across the platform.

### Prometheus

Scrapes application metrics from the services and stores time-series monitoring data.

### Loki

Collects and indexes logs from Kubernetes workloads.

### Tempo

Stores distributed traces and enables visibility into cross-service request flow.

### Grafana Alloy

Collects Kubernetes logs and forwards them into Loki.

Together, these components make it possible to answer operational questions such as:

- Which service is slow?
- Which request path is failing?
- What logs belong to a particular trace?
- Which services are talking to each other?

## Tech Stack

- Java 21
- Spring Boot
- Spring Cloud
- Spring Cloud Gateway
- Spring Cloud Config
- Spring Cloud Stream
- Apache Kafka
- Spring Security
- OAuth2 Resource Server
- Keycloak
- Kubernetes
- Helm
- Docker
- Grafana
- Prometheus
- Loki
- Tempo
- Grafana Alloy

## Project Structure

```text
section_17/
├── accounts/         # Accounts domain service
├── cards/            # Cards domain service
├── configserver/     # Centralized config service
├── gatewayserver/    # API gateway
├── loans/            # Loans domain service
├── message/          # Async messaging / communication service
├── helm/             # Older Helm assets
├── helm-new/         # Main Helm-based deployment structure
└── kubernetes/       # Kubernetes manifests
```

Inside `helm-new/`, the project is split into reusable deployment layers:

- shared chart logic
- service charts
- environment charts
- observability charts

## Request Flow

### Synchronous Flow

1. A client sends a request to the API gateway.
2. The gateway routes the request to the appropriate microservice.
3. The service processes the request and may call another service when needed.
4. The request produces logs, metrics, and traces along the way.

### Asynchronous Flow

1. A service publishes an event to Kafka.
2. The `message` service consumes the event.
3. The event pipeline becomes visible through application logs and distributed traces.

## Distributed Systems Concepts Demonstrated

This project was designed to showcase the kinds of concerns that appear in distributed systems work.

It is also intended to demonstrate engineering range in a portfolio setting: service design, platform integration, deployment automation, cloud-native operations, and observability across service boundaries.

### Service Decomposition

Business responsibilities are separated into multiple services instead of being handled in a single application.

### Centralized Configuration

Runtime configuration is externalized and loaded through Config Server rather than hardcoded into every service.

### Service Discovery

Services can locate each other dynamically in Kubernetes instead of relying only on fixed local addresses.

### Edge Routing

An API gateway is used to centralize ingress and route requests into internal services.

### Asynchronous Messaging

Kafka introduces loose coupling and event-driven communication between services.

### Security at Scale

Authentication and authorization are delegated to Keycloak so security can be managed consistently across services.

### Observability

The system includes metrics, logs, traces, and service graphs, which are critical in real distributed environments where debugging by local logs alone is not enough.

### Kubernetes Packaging

The project is not only written as microservices but also packaged and deployed as a platform using Helm and Kubernetes.

## Running Locally

Each service is a standalone Spring Boot application and can be run independently for development.

Example:

```bash
cd accounts
./mvnw spring-boot:run
```

You can repeat the same pattern for:

- `cards`
- `loans`
- `configserver`
- `gatewayserver`
- `message`

For full local execution, supporting services such as Kafka and Keycloak are also needed.

## Deploying to Kubernetes

The preferred deployment layout is under `helm-new/`.

Example workflow:

```bash
helm dependency update helm-new/environments/prod-env
helm upgrade --install eazybank helm-new/environments/prod-env -n default
```

Observability components can be installed separately from their charts under `helm-new/`, for example:

- Grafana
- Prometheus
- Loki
- Tempo
- Alloy

## Security

The project integrates with Keycloak for identity and access management. Services are designed to work with OAuth2/JWT-based resource server configurations, and the gateway can act as the main secured entry point.

## Configuration Management

The Config Server is configured to load from a Git-based configuration source. This helps separate deployment configuration from application code and is a common microservices pattern for environment-specific settings.

## What I Learned

This project helped reinforce the difference between writing microservices and operating a distributed system.

Important lessons from building and running it include:

- deployment configuration matters as much as application code
- observability is essential once requests cross service boundaries
- container image and Kubernetes configuration drift can cause real runtime issues
- event-driven flows add power but also add debugging complexity
- Helm packaging is valuable for repeatable deployment, but chart structure must stay consistent

It also gave me a concrete project I can use to discuss tradeoffs in interviews or demos, especially around:

- synchronous versus asynchronous communication
- centralized versus local configuration
- security boundaries at the gateway and service level
- what it takes to debug a distributed system once traffic spans multiple services

## Future Improvements

- Add CI/CD pipelines for image build and deployment
- Add architecture and sequence diagrams
- Add automated integration and deployment tests
- Improve secret management for production use
- Add sample API collections for demo use
- Add a dedicated README section for observability dashboards
- Harden production defaults for public deployment

## License

This project is provided for learning, experimentation, and demonstration purposes. Add a formal license file before publishing publicly if needed.
