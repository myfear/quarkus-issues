# Quarkus GitHub issues – downstream product optimization

**Generated:** 2026-03-01 10:00 UTC  
**Total open issues (excluding PRs):** 2408

---

## 1. Summary by GitHub area

| Area | Count |
|------|-------|
| Uncategorized (no area) | 249 |
| area/kubernetes | 154 |
| area/housekeeping | 123 |
| area/panache | 115 |
| area/smallrye | 113 |
| area/kotlin | 112 |
| area/gradle | 102 |
| area/testing | 97 |
| area/rest | 93 |
| area/security | 92 |
| area/devservices | 91 |
| area/devmode | 84 |
| area/hibernate-orm | 83 |
| area/documentation | 81 |
| area/native-image | 80 |
| area/cli | 75 |
| area/devtools | 66 |
| area/maven | 64 |
| area/tracing | 57 |
| area/vertx | 56 |
| area/oidc | 52 |
| area/core | 52 |
| area/amazon-lambda | 51 |
| area/hibernate-reactive | 48 |
| area/container-image | 48 |
| area/rest-client | 48 |
| area/dev-ui | 46 |
| area/logging | 41 |
| area/qute | 40 |
| area/config | 39 |
| area/metrics | 39 |
| area/mongodb | 36 |
| area/grpc | 36 |
| area/cache | 36 |
| area/quarkiverse | 35 |
| area/spring | 31 |
| area/graphql | 30 |
| area/arc | 28 |
| area/agroal | 28 |
| area/openapi | 27 |
| area/jbang | 25 |
| area/codestarts | 24 |
| area/persistence | 22 |
| area/narayana | 21 |
| area/reactive-sql-clients | 19 |
| area/jdbc | 18 |
| area/resteasy-classic | 18 |
| area/kafka | 17 |
| area/infinispan | 16 |
| area/continuous-testing | 16 |
| area/reactive-messaging | 15 |
| area/user-experience | 15 |
| area/platform | 15 |
| area/context-propagation | 13 |
| area/jackson | 13 |
| area/build | 13 |
| area/redis | 13 |
| area/keycloak | 13 |
| area/health | 13 |
| area/elasticsearch | 12 |
| area/hibernate-search | 12 |
| area/liquibase | 12 |
| area/funqy | 12 |
| area/undertow | 12 |
| area/flyway | 11 |
| area/kafka-streams | 11 |
| area/virtual-threads | 10 |
| area/hibernate-validator | 10 |
| area/scheduler | 9 |
| area/infra | 9 |
| area/azure-functions | 8 |
| area/swagger-ui | 8 |
| area/mutiny | 7 |
| area/netty | 6 |
| area/securepipeline | 6 |
| area/bootstrap | 5 |
| area/amazon-services | 5 |
| area/reactive | 5 |
| area/google-cloud-functions | 5 |
| area/webauthn | 5 |
| area/classloader | 4 |
| area/tls | 4 |
| area/registry | 4 |
| area/websockets | 3 |
| area/vault | 3 |
| area/graphics | 3 |
| area/neo4j | 3 |
| area/picocli | 3 |
| area/jakarta | 3 |
| area/upgradetool | 3 |
| area/keycloak-authorization | 3 |
| area/java-25 | 2 |
| area/performance | 2 |
| area/stork | 2 |
| area/jaxb | 2 |
| area/mandrel | 2 |
| area/fault-tolerance | 2 |
| area/infra-automation | 2 |
| area/mailer | 1 |
| area/schema-registry | 1 |
| area/reactive-streams-operators | 1 |
| area/docstyle | 1 |
| area/undertow-websockets | 1 |
| area/lra | 1 |
| area/marketplace | 1 |
| area/adr | 1 |
| area/kogito | 1 |
| area/artemis | 1 |

## 2. Summary by kind

| Kind | Count |
|------|-------|
| kind/enhancement | 1257 |
| kind/bug | 662 |
| No kind | 294 |
| kind/extension-proposal | 59 |
| kind/question | 55 |
| kind/epic | 49 |
| kind/bug-thirdparty | 44 |
| kind/new-feature | 10 |

## 3. Custom product buckets (for RHBQ / IBM Build)

| Bucket | Total | Bugs | Enhancements |
|--------|-------|------|--------------|
| DevEx/Tooling | 506 | 189 | 239 |
| Other | 369 | 61 | 231 |
| Data/Persistence | 335 | 94 | 196 |
| Cloud/Serverless | 262 | 84 | 137 |
| Web/API | 197 | 83 | 106 |
| Observability | 181 | 63 | 99 |
| Security | 127 | 25 | 86 |
| Languages/Ecosystem | 119 | 40 | 46 |
| Maintenance | 99 | 8 | 13 |
| Runtime/DI | 97 | 26 | 45 |
| Documentation | 81 | 18 | 42 |
| Messaging | 35 | 15 | 17 |

## 4. Optimization potential

### Top areas by open issue volume

- **Uncategorized (no area)**: 251
- **area/kubernetes**: 155
- **area/housekeeping**: 123
- **area/panache**: 117
- **area/smallrye**: 114
- **area/kotlin**: 114
- **area/gradle**: 102
- **area/testing**: 97
- **area/rest**: 93
- **area/security**: 92

### Top areas by open bugs (stability / backport candidates)

- **area/kotlin**: 67
- **area/gradle**: 67
- **area/smallrye**: 44
- **area/devmode**: 40
- **area/rest**: 39
- **area/panache**: 36
- **area/amazon-lambda**: 35
- **area/native-image**: 35
- **area/kubernetes**: 35
- **area/vertx**: 28

### Top areas by open enhancements (feature-gap candidates)

- **Uncategorized (no area)**: 156
- **area/kubernetes**: 89
- **area/panache**: 74
- **area/smallrye**: 57
- **area/security**: 55
- **area/testing**: 52
- **area/cli**: 49
- **area/hibernate-orm**: 48
- **area/devservices**: 48
- **area/rest**: 48

### Top product buckets by volume

- **DevEx/Tooling**: 506
- **Other**: 369
- **Data/Persistence**: 335
- **Cloud/Serverless**: 262
- **Web/API**: 197
- **Observability**: 181
- **Security**: 127
- **Languages/Ecosystem**: 119
- **Maintenance**: 99
- **Runtime/DI**: 97

## 4b. Summary by state

| State | Count |
|-------|-------|
| open | 2408 |

## 4c. Summary by priority

(No priority labels in dataset)

## 4d. Time-series (backlog age, MTTR)

- Open issues: 2408
- Average age (days) of issues with created_at: 994.4
- Closed issues with MTTR: 0; average MTTR (days): n/a

## 4e. Issues by assignee (top 10)

- **(unassigned)**: 2408

## 4f. Issues by milestone (top 10)

(No milestones in dataset)

## 5. PM relevance

| Bucket | PM relevance | Count |
|--------|---------------|-------|
| DevEx/Tooling | medium | 506 |
| Other | low | 369 |
| Data/Persistence | high | 335 |
| Cloud/Serverless | medium | 262 |
| Web/API | high | 197 |
| Observability | medium | 181 |
| Security | high | 127 |
| Languages/Ecosystem | medium | 119 |
| Maintenance | low | 99 |
| Runtime/DI | high | 97 |
| Documentation | medium | 81 |
| Messaging | medium | 35 |

## 6. Upstream relevance

| Tier | Count |
|------|-------|
| high | 0 |
| medium | 0 |
| low | 2408 |

### High upstream relevance by bucket

