# Fivesec Bind DNS REST API

> RESTful management API for [BIND](https://www.isc.org/bind/) DNS records – forward and reverse lookup zones made simple.  
> Built for modern infrastructure automation with a security-first approach.

## Content

- [Features](#features)
- [Quick Start](#quick-start)
- [Prerequisites](#prerequisites)
- [Docker](#run-with-docker)
- [API Overview](#api-overview)
- [Config](#fvsc-dns-config)
- [Authentication](#authentication)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)
- [Fivesec](#about-fivesec)
---

## Features

- Manage **DNS records** over REST
- Supports forward **and** reverse lookup zones
- Current record types:
    - `A`
    - `AAAA`
    - `NS`
    - `MX`
    - `CNAME`
    - `SRV`
    - `TXT`
    - `PTR`
- Authentication with API Key (OAuth support planned)
- Ready for automation and CI/CD integration
- Built-in validation for record data

More record types coming in future releases.

---

## Quick Start

### Prerequisites

- Running BIND server with DDNS + TSIG enabled
- Java 21+
- Postgres Database
- Docker (optional, for containerized usage)

### Example bind config

Docker Compose config. You can find the bind configuration which is mounted inside ./backend/bind

```yaml
services:
  postgres:
    image: 'postgres:17.5-alpine'
    environment:
      - 'POSTGRES_DB=fvsc_dns'
      - 'POSTGRES_PASSWORD=secret'
      - 'POSTGRES_USER=myuser'
    ports:
      - '9555:5432'

  bind:
    image: ubuntu/bind9:latest
    container_name: bind
    ports:
      - "5553:53/udp"
      - "5553:53/tcp"
    volumes:
      - ./bind/named.conf:/etc/bind/named.conf
      - ./bind/named.conf.local:/etc/bind/named.conf.local
      - ./bind/named.conf.options:/etc/bind/named.conf.options
      - ./bind/zones:/var/lib/bind/zones
      - ./bind/ddns.key:/etc/bind/keys/ddns.key:ro
    restart: unless-stopped
    user: "100:101"
```

### Run with Docker

Build docker image:

```bash
# Run inside the ./backend folder
docker build -t fivesec-dns-api .
```

Running the image:
```bash
docker run -d \
  -p 8080:8080 \
  -e API_KEY=your-secret-key \
  \
  # Database
  -e SPRING_DATASOURCE_URL=jdbc:postgresql:// localhost:5432/fvsc_dns \
  -e SPRING_DATASOURCE_USERNAME=myuser \
  -e SPRING_DATASOURCE_PASSWORD=secret \
  \
  # FVSC DNS Config
  -e FVSC_DNS_DNS_SERVER_ADDRESS=127.0.0.1 \
  -e FVSC_DNS_PORT=53 \
  -e FVSC_DNS_DNS_KEY=XsZV872j4qJ7O8b8jcpMurk28dvonheNvij1HoIdlp4= \
  -e FVSC_DNS_DNS_KEY_NAME=ddns-key \
  -e FVSC_DNS_AUTHENTICATION_STRATEGY=api-key \
  -e FVSC_DNS_API_KEY=your-secret-key \
  \
  fivesec/fivesec-dns-api:latest

```

## Docker Basics
```bash
-d
```
Run the container in **detached mode** (in the background).

```bash
-p 8080:8080
```
Map **container port 8080** → **host port 8080**, so you can reach the API at `http://localhost:8080`.

---

## Application Security
```bash
-e API_KEY=your-secret-key
```
- Secret key for **API authentication**.
- Checked by your application when clients call the API.
- See API Document for further information
---

## Database Config (PostgreSQL)
```bash
-e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/fvsc_dns
-e SPRING_DATASOURCE_USERNAME=myuser
-e SPRING_DATASOURCE_PASSWORD=secret
```
- **`SPRING_DATASOURCE_URL`** → JDBC connection string for PostgreSQL.  
  ⚠️ `localhost` inside Docker refers to the container itself, not your host.
    - Use `host.docker.internal` (Mac/Win) or host IP (Linux) if Postgres runs on the host.
- **`SPRING_DATASOURCE_USERNAME`** → Database username.
- **`SPRING_DATASOURCE_PASSWORD`** → Database password.

---

##  FVSC DNS Config
Custom application properties (`FVSC_DNS_*`) for DNS integration.

```bash
-e FVSC_DNS_DNS_SERVER_ADDRESS=127.0.0.1
```
- IP address of the **DNS server** (BIND).
- `127.0.0.1` → Assumes DNS runs in the same container (usually not the case).

```bash
-e FVSC_DNS_PORT=53
```
- Port for DNS server (default **53**).

```bash
-e FVSC_DNS_DNS_KEY=XsZV872j4qJ7O8b8jcpMurk28dvonheNvij1HoIdlp4=
-e FVSC_DNS_DNS_KEY_NAME=ddns-key
```
- **TSIG authentication** for secure DNS updates.
    - `DNS_KEY` → Shared secret (base64 encoded).
    - `DNS_KEY_NAME` → Identifier for the TSIG key (configured in DNS server).

```bash
-e FVSC_DNS_AUTHENTICATION_STRATEGY=api-key
-e FVSC_DNS_API_KEY=your-secret-key
```
- Defines **how the API authenticates requests**.
    - `AUTHENTICATION_STRATEGY=api-key` → Requires clients to send an API key.
    - `API_KEY` → The actual secret clients must provide.

---

## Image
```bash
fivesec/fivesec-dns-api:latest
```
- Runs the container from the Docker image.
- Must match the tag you built (`docker build -t fivesec-dns-api .`).

---

### Run locally

Before running make sure that the postgres database is up and running. Example is inside the ./backend/compose.yaml

```bash
./gradlew bootRun
```

API will be available at:  
`http://localhost:8080`

---

## API Overview

The REST API is fully documented via **OpenAPI**:

See the [API Documentation](./openapi.json).

---

## Authentication

### API Key (current)

Provide the key via `x-api-key` header:

```http
GET /api/v1/dns/records
x-api-key: your-secret-key
```

### OAuth2 (planned)

Future releases will support OAuth2/OIDC for enterprise-grade authentication.

---

## Example: Create a Record

### Request

```http
POST /api/v1/dns/records
Content-Type: application/json
x-api-key: your-secret-key

{
  "type": "A",
  "name": "app.home.lab",
  "zone": "home.lab",
  "ttl": 600,
  "content": "192.168.0.150"
}
```

### Response

```json
{
  "id": "0f5b34e1-29e2-4c17-8b2d-75c09b112fa2",
  "zone": "home.lab",
  "type": "A",
  "name": "app.home.lab",
  "content": "192.168.0.150",
  "ttl": 600,
  "status": "SYNCHRONIZED",
  "createdAt": "2025-09-23T08:45:12Z"
}
```

---


## Roadmap

- [ ] OAuth2 / OIDC Authentication
- [ ] Extended record type support (SOA, CAA, DS, DNSSEC-related)
- [ ] Helm chart for Kubernetes deployment
- [ ] Metrics endpoint (Prometheus/Grafana)

Contributions are welcome – open an issue or PR.

---

## Contributing

We love contributions ❤️  
See our [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

---

## License

[MIT License](./LICENSE) – free for personal and commercial use.

---

## About Fivesec

Fivesec builds open-source and enterprise-ready security, ai & infrastructure tools.  
Visit our Homepage for more information [Fivesec](https://fivesec.de/de/fivesec-de/).
