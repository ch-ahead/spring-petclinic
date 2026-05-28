# Secret Management Setup

This document describes how to set up Google Secret Manager integration for the Pet Clinic application.

## Prerequisites

1. Google Cloud Project with Secret Manager API enabled
2. Kubernetes cluster with Workload Identity enabled
3. External Secrets Operator installed in the cluster

## Setup Steps

### 1. Create Google Cloud Service Account

```bash
# Create a Google Service Account
gcloud iam service-accounts create petclinic-gsa \
    --description="Service account for Pet Clinic secret access" \
    --display-name="Pet Clinic GSA"

# Grant Secret Manager access
gcloud projects add-iam-policy-binding ${GCP_PROJECT_ID} \
    --member="serviceAccount:petclinic-gsa@${GCP_PROJECT_ID}.iam.gserviceaccount.com" \
    --role="roles/secretmanager.secretAccessor"
```

### 2. Configure Workload Identity

```bash
# Enable Workload Identity binding
gcloud iam service-accounts add-iam-policy-binding \
    petclinic-gsa@${GCP_PROJECT_ID}.iam.gserviceaccount.com \
    --role roles/iam.workloadIdentityUser \
    --member "serviceAccount:${GCP_PROJECT_ID}.svc.id.goog[default/petclinic-workload-identity]"
```

### 3. Create Secrets in Google Secret Manager

```bash
# Create database username secret
echo -n "petclinic_user" | gcloud secrets create db-username --data-file=-

# Create database password secret
echo -n "$(openssl rand -base64 32)" | gcloud secrets create db-password --data-file=-
```

### 4. Install External Secrets Operator

```bash
helm repo add external-secrets https://charts.external-secrets.io
helm install external-secrets external-secrets/external-secrets -n external-secrets-system --create-namespace
```

### 5. Set Environment Variables

```bash
export GCP_PROJECT_ID="your-project-id"
export GCP_CLUSTER_LOCATION="your-cluster-location"
export GCP_CLUSTER_NAME="your-cluster-name"
```

### 6. Deploy the Application

```bash
# Apply the Kubernetes manifests
envsubst < k8s/db.yml | kubectl apply -f -
kubectl apply -f k8s/petclinic.yml
```

## Local Development

For local development, use environment variables or Docker secrets:

```bash
# Set environment variables
export POSTGRES_USER="petclinic_user"
export POSTGRES_PASS="your_secure_password"
export MYSQL_USER="petclinic_user"
export MYSQL_PASS="your_secure_password"

# Or use Docker Compose with secrets
docker-compose up
```

## Security Best Practices

1. **Never commit secrets to version control**
2. **Use least privilege access for service accounts**
3. **Rotate secrets regularly**
4. **Monitor secret access logs**
5. **Use different secrets for different environments**

## Troubleshooting

### Check External Secret Status
```bash
kubectl describe externalsecret demo-db-credentials
```

### Verify Secret Creation
```bash
kubectl get secret demo-db -o yaml
```

### Check Workload Identity
```bash
kubectl describe serviceaccount petclinic-workload-identity
```