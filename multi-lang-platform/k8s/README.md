# Kubernetes (illustrative, not production-hardened)

These manifests sketch how the two services map to Deployments/Services. **You must** supply Secrets (`jwt-secret`, DB passwords), an Ingress, and production Kafka/Redis operators separately.

Apply order (after creating namespaces & secrets):

```bash
kubectl apply -f k8s/java-core-deployment.yaml
kubectl apply -f k8s/node-gateway-deployment.yaml
```

Tune probes, resource requests, and pod security contexts before any real cluster use.
