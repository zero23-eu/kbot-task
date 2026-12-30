# kbot

Telegram bot with a full CI/CD pipeline.

```mermaid
flowchart LR
  Dev[Developer] -->|push to develop| GH[GitHub Actions]
  GH --> T[make test]
  T --> B[make image]
  B -->|push| R[(ghcr.io)]
  GH -->|update tag in helm/values.yaml| G[Git repo]
  G -->|watch| A[ArgoCD]
  R -->|pull image| K[Kubernetes]
  A -->|sync helm chart| K
  K --> Bot[Telegram bot pod]
```

Image: `ghcr.io/zero23-eu/kbot-task:<version>-linux-amd64`

## Deploy
```
kubectl apply -f argocd/application.yaml
kubectl -n demo create secret generic kbot --from-literal=token=<TELE_TOKEN>
```
The chart's `secret.value` defaults to empty; to let the chart create the secret use `--set secret.value=<TELE_TOKEN>`.
