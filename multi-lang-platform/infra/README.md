# Example Prometheus scrape (not auto-wired in Compose)

Add a Prometheus service locally if you want metrics practice:

```yaml
scrape_configs:
  - job_name: java-core
    metrics_path: /actuator/prometheus
    static_configs:
      - targets: ['host.docker.internal:8080']
```

This repo ships `infra/prometheus-scrape.example.yml` as a copy-paste fragment.
