# Quarkus issues – management report

Generated: 2026-03-01 10:00 UTC | Total issues: 2408

## 1. Investment Mix (resource allocation)

Where engineering effort is going by bucket (innovation vs maintenance).

![Investment Mix](report-charts/investment-mix.png)

| Bucket | Count | % |
|--------|-------|---|
| DevEx/Tooling | 506 | 21.0% |
| Other | 369 | 15.3% |
| Data/Persistence | 335 | 13.9% |
| Cloud/Serverless | 262 | 10.9% |
| Web/API | 197 | 8.2% |
| Observability | 181 | 7.5% |
| Security | 127 | 5.3% |
| Languages/Ecosystem | 119 | 4.9% |
| Maintenance | 99 | 4.1% |
| Runtime/DI | 97 | 4.0% |
| Documentation | 81 | 3.4% |
| Messaging | 35 | 1.5% |

## 2. Stability Index (bug vs enhancement ratio)

Buckets by total issue volume and ratio of bugs to enhancements.

![Stability Index](report-charts/stability-index.png)

### Drill-down by bucket

| Bucket | Total | Bugs | Enhancements | Ratio |
|--------|-------|------|--------------|-------|
| DevEx/Tooling | 506 | 189 | 239 | 0.44 |
| Other | 374 | 61 | 231 | 0.21 |
| Data/Persistence | 337 | 94 | 196 | 0.32 |
| Cloud/Serverless | 264 | 84 | 137 | 0.38 |
| Web/API | 201 | 83 | 106 | 0.44 |
| Observability | 184 | 63 | 99 | 0.39 |
| Security | 127 | 25 | 86 | 0.23 |
| Languages/Ecosystem | 122 | 40 | 46 | 0.47 |
| Maintenance | 100 | 8 | 13 | 0.38 |
| Runtime/DI | 97 | 26 | 45 | 0.37 |
| Documentation | 81 | 18 | 42 | 0.30 |
| Messaging | 37 | 15 | 17 | 0.47 |

### Areas driving bugs (per bucket)

**DevEx/Tooling**
- area/gradle: 67 bugs
- area/devmode: 40 bugs
- area/testing: 28 bugs
- area/devservices: 27 bugs
- area/maven: 21 bugs
- area/cli: 17 bugs
- area/devtools: 12 bugs
- area/continuous-testing: 8 bugs
- area/upgradetool: 2 bugs
- area/build: 1 bugs

**Data/Persistence**
- area/panache: 36 bugs
- area/hibernate-orm: 21 bugs
- area/hibernate-reactive: 15 bugs
- area/agroal: 14 bugs
- area/jdbc: 9 bugs
- area/mongodb: 9 bugs
- area/cache: 9 bugs
- area/infinispan: 8 bugs
- area/liquibase: 6 bugs
- area/narayana: 6 bugs
- area/hibernate-validator: 4 bugs
- area/reactive-sql-clients: 4 bugs
- area/flyway: 4 bugs
- area/redis: 3 bugs
- area/hibernate-search: 1 bugs
- area/elasticsearch: 1 bugs
- area/lra: 1 bugs

**Cloud/Serverless**
- area/kubernetes: 35 bugs
- area/amazon-lambda: 35 bugs
- area/native-image: 35 bugs
- area/container-image: 24 bugs
- area/azure-functions: 4 bugs
- area/funqy: 4 bugs
- area/google-cloud-functions: 2 bugs

**Web/API**
- area/rest: 39 bugs
- area/grpc: 27 bugs
- area/graphql: 18 bugs
- area/rest-client: 17 bugs
- area/openapi: 16 bugs
- area/resteasy-classic: 11 bugs
- area/qute: 6 bugs
- area/websockets: 1 bugs
- area/stork: 1 bugs

**Observability**
- area/smallrye: 44 bugs
- area/tracing: 20 bugs
- area/metrics: 13 bugs
- area/logging: 11 bugs
- area/health: 2 bugs

**Security**
- area/security: 24 bugs
- area/oidc: 14 bugs
- area/keycloak: 6 bugs
- area/securepipeline: 5 bugs
- area/keycloak-authorization: 1 bugs
- area/vault: 1 bugs
- area/tls: 1 bugs

**Languages/Ecosystem**
- area/kotlin: 67 bugs
- area/jackson: 7 bugs
- area/spring: 6 bugs
- area/jaxb: 1 bugs
- area/quarkiverse: 1 bugs
- area/kogito: 1 bugs

**Maintenance**
- area/housekeeping: 5 bugs
- area/netty: 4 bugs
- area/picocli: 3 bugs
- area/scheduler: 2 bugs
- area/infra: 1 bugs
- area/performance: 1 bugs
- area/fault-tolerance: 1 bugs
- area/mailer: 1 bugs
- area/graphics: 1 bugs

**Runtime/DI**
- area/arc: 12 bugs
- area/core: 9 bugs
- area/context-propagation: 6 bugs
- area/mutiny: 5 bugs
- area/classloader: 3 bugs
- area/jakarta: 2 bugs
- area/bootstrap: 1 bugs
- area/reactive: 1 bugs
- area/reactive-streams-operators: 1 bugs

**Documentation**
- area/documentation: 18 bugs

**Messaging**
- area/kafka: 10 bugs
- area/reactive-messaging: 7 bugs
- area/kafka-streams: 2 bugs

## 3. Triage & Backlog Health

- **Untriaged (no kind):** 294
- **In bucket Other:** 369
- **Intersection (no kind and Other):** 36

### Aging (untriaged by days open)

| Issue # | Title | Days open | Bucket |
|---------|-------|-----------|--------|
| [#564](https://github.com/quarkusio/quarkus/issues/564) | Consider writing cluster singleton implementation for Kub... | 2598 | Other |
| [#676](https://github.com/quarkusio/quarkus/issues/676) | Make sure builds are repeatable | 2586 | Other |
| [#733](https://github.com/quarkusio/quarkus/issues/733) | Properly document how to deal with build items and config... | 2583 | Other |
| [#1366](https://github.com/quarkusio/quarkus/issues/1366) | Need Native binary naming convention | 2548 | Other |
| [#1387](https://github.com/quarkusio/quarkus/issues/1387) | Describe in the native guide how to set memory usage for ... | 2546 | Documentation |
| [#1605](https://github.com/quarkusio/quarkus/issues/1605) | Provide a user-facing API to deal with GraalVM options | 2537 | Other |
| [#1620](https://github.com/quarkusio/quarkus/issues/1620) | Tuning guide | 2536 | Documentation |
| [#1690](https://github.com/quarkusio/quarkus/issues/1690) | Define and document API for extensions developers | 2532 | Other |
| [#1689](https://github.com/quarkusio/quarkus/issues/1689) | Define and document end user facing API | 2532 | Other |
| [#1693](https://github.com/quarkusio/quarkus/issues/1693) | Provide a way for the augmentation embedding process to p... | 2531 | Other |
| [#1753](https://github.com/quarkusio/quarkus/issues/1753) | Improve interaction with CQRS and Event Sourcing framewor... | 2529 | Other |
| [#1762](https://github.com/quarkusio/quarkus/issues/1762) | javax.xml.parsers.FactoryConfigurationError: Provider org... | 2528 | Other |
| [#1957](https://github.com/quarkusio/quarkus/issues/1957) | Investigate coroutines | 2517 | Other |
| [#2003](https://github.com/quarkusio/quarkus/issues/2003) | Document how to create a multi-module Maven project | 2515 | Documentation |
| [#2101](https://github.com/quarkusio/quarkus/issues/2101) | Better handling of optional dependencies | 2511 | Other |
| [#2090](https://github.com/quarkusio/quarkus/issues/2090) | Separate Gradle getting started from the Maven one | 2511 | DevEx/Tooling |
| [#2290](https://github.com/quarkusio/quarkus/issues/2290) | Allow security passthrough | 2497 | Other |
| [#2303](https://github.com/quarkusio/quarkus/issues/2303) | Add support for optional predicates in Panache | 2496 | Data/Persistence |
| [#5665](https://github.com/quarkusio/quarkus/issues/5665) | Introduce a consistent deprecation methodology | 2291 | Other |
| [#6103](https://github.com/quarkusio/quarkus/issues/6103) | Improve developer experience of remote-dev | 2271 | Other |
| [#6210](https://github.com/quarkusio/quarkus/issues/6210) | Improve extension descriptions | 2266 | Other |
| [#6536](https://github.com/quarkusio/quarkus/issues/6536) | Database/Cache not shared between the integration test an... | 2238 | Other |
| [#6624](https://github.com/quarkusio/quarkus/issues/6624) | MS SQL Server version in jpa-mssql | 2233 | Maintenance |
| [#6650](https://github.com/quarkusio/quarkus/issues/6650) | Reuse the runtime BOM as a source of versions for the ind... | 2231 | Maintenance |
| [#6846](https://github.com/quarkusio/quarkus/issues/6846) | Please update building native image documentation for the... | 2223 | Maintenance |
| [#7239](https://github.com/quarkusio/quarkus/issues/7239) | Multiple occurrences of Windows builds failing in Kafka ITs | 2203 | Maintenance |
| [#7295](https://github.com/quarkusio/quarkus/issues/7295) | Temporarily Disable Select Tests on AArch64 | 2201 | Other |
| [#7374](https://github.com/quarkusio/quarkus/issues/7374) | Investigate why the Kubernetes Client extension takes a l... | 2197 | Cloud/Serverless |
| [#8027](https://github.com/quarkusio/quarkus/issues/8027) | Liquibase - Parse changelog files at static init | 2171 | Other |
| [#8024](https://github.com/quarkusio/quarkus/issues/8024) | Improve test coverage of the Kafka Connector | 2171 | Maintenance |
| [#8094](https://github.com/quarkusio/quarkus/issues/8094) | Document the process to include extensions in quarkus-pla... | 2168 | Maintenance |
| [#8525](https://github.com/quarkusio/quarkus/issues/8525) | Enhance JavaDoc for "quarkus-hibernate-orm" and "quarkus-... | 2150 | Data/Persistence |
| [#8587](https://github.com/quarkusio/quarkus/issues/8587) | Enhance code quality and maintainability by using Sonarcloud | 2145 | Maintenance |
| [#8646](https://github.com/quarkusio/quarkus/issues/8646) | [CI] - Camel Quarkus extensions + Quarkus main | 2143 | Maintenance |
| [#8723](https://github.com/quarkusio/quarkus/issues/8723) | Investiguate possible improvement of extension's deployme... | 2139 | Maintenance |
| [#8821](https://github.com/quarkusio/quarkus/issues/8821) | Handle validation of Mutiny Uni/Multi types | 2136 | Data/Persistence |
| [#8912](https://github.com/quarkusio/quarkus/issues/8912) | Check Quarkus producer beans for missing scope on produce... | 2132 | Maintenance |
| [#8961](https://github.com/quarkusio/quarkus/issues/8961) | quarkus-extension.yaml reference | 2131 | Maintenance |
| [#9269](https://github.com/quarkusio/quarkus/issues/9269) | Improve context propagation performance | 2117 | Runtime/DI |
| [#9338](https://github.com/quarkusio/quarkus/issues/9338) | Offer Tekton task for Quarkus build (including native) | 2115 | DevEx/Tooling |
| [#9650](https://github.com/quarkusio/quarkus/issues/9650) | Rethink the notion of transaction and interceptors | 2103 | Other |
| [#10302](https://github.com/quarkusio/quarkus/issues/10302) | Changelog could be more "readable" | 2073 | Maintenance |
| [#10954](https://github.com/quarkusio/quarkus/issues/10954) | Document how to use OpenShift/Kubernetes security with Qu... | 2045 | Cloud/Serverless |
| [#11563](https://github.com/quarkusio/quarkus/issues/11563) | [CI] - OptaPlanner + Quarkus main | 2014 | Maintenance |
| [#11754](https://github.com/quarkusio/quarkus/issues/11754) | Codestart files processing order and data override order ... | 2007 | DevEx/Tooling |
| [#11745](https://github.com/quarkusio/quarkus/issues/11745) | Our Windows CI does not run all the tests | 2007 | Maintenance |
| [#12015](https://github.com/quarkusio/quarkus/issues/12015) | Create RH-SSO CI job  | 1998 | Maintenance |
| [#12106](https://github.com/quarkusio/quarkus/issues/12106) | Add some Javadoc to the Codestart API | 1993 | DevEx/Tooling |
| [#12400](https://github.com/quarkusio/quarkus/issues/12400) | Document the Quarkus internals | 1978 | Documentation |
| [#12486](https://github.com/quarkusio/quarkus/issues/12486) | [CI] - Kogito extension + Quarkus main | 1975 | Maintenance |

## 4. Ecosystem & Integration

Total issues in **Languages/Ecosystem**: 119

| Area | Count |
|------|-------|
| area/kotlin | 112 |
| area/spring | 31 |
| area/jackson | 13 |
| area/jaxb | 2 |
| area/quarkiverse | 35 |
| area/kogito | 1 |
