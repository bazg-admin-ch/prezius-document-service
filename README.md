# prezius-document-service

Prezius Document Service generates and distributes documents for the Swiss Federal Office for Customs and Border Security's precious-metal control processes. It reacts to events from other Prezius services and integrates with document rendering, storage and notification services.

## Features

- Generate registration certificates and PDF summaries.
- Create cost summaries and publish analysis test reports.
- Store process documents and notify the relevant business partners.

## Build and usage

Use Java 25 and Maven. Run `mvn verify` from the repository root to build and test the service. This repository contains a backend service, not a standalone document editor or frontend.

Builds require access to the configured artifact repositories. Configure database, messaging, authentication, document rendering, document storage and connected service endpoints before starting the executable service JAR. The published source does not include the external services or a complete deployment environment.

## Contributions

This repository is published for transparency. We do not accept contributions from the public.
See [CONTRIBUTING.md](CONTRIBUTING.md) for the contribution policy.

## License

Licensed under the [Apache License 2.0](LICENSE).
See [third-party licenses](THIRD-PARTY-LICENSES.md) for dependency notices.
