#!/bin/bash

# Setup script for Google Secret Manager integration
# This script creates the necessary secrets and service accounts

set -e

# Check if required environment variables are set
if [ -z "$GCP_PROJECT_ID" ]; then
    echo "Error: GCP_PROJECT_ID environment variable is not set"
    exit 1
fi

echo "Setting up secrets for project: $GCP_PROJECT_ID"

# Enable required APIs
echo "Enabling required Google Cloud APIs..."
gcloud services enable secretmanager.googleapis.com --project=$GCP_PROJECT_ID
gcloud services enable container.googleapis.com --project=$GCP_PROJECT_ID

# Create Google Service Account
echo "Creating Google Service Account..."
gcloud iam service-accounts create petclinic-gsa \
    --description="Service account for Pet Clinic secret access" \
    --display-name="Pet Clinic GSA" \
    --project=$GCP_PROJECT_ID || echo "Service account may already exist"

# Grant Secret Manager access
echo "Granting Secret Manager access..."
gcloud projects add-iam-policy-binding $GCP_PROJECT_ID \
    --member="serviceAccount:petclinic-gsa@$GCP_PROJECT_ID.iam.gserviceaccount.com" \
    --role="roles/secretmanager.secretAccessor"

# Generate secure passwords
DB_USERNAME="petclinic_user"
DB_PASSWORD=$(openssl rand -base64 32)

# Create secrets in Google Secret Manager
echo "Creating database username secret..."
echo -n "$DB_USERNAME" | gcloud secrets create db-username \
    --data-file=- \
    --project=$GCP_PROJECT_ID || echo "Secret may already exist"

echo "Creating database password secret..."
echo -n "$DB_PASSWORD" | gcloud secrets create db-password \
    --data-file=- \
    --project=$GCP_PROJECT_ID || echo "Secret may already exist"

# Create local secret files for development
echo "Creating local secret files for development..."
mkdir -p secrets
echo -n "$DB_PASSWORD" > secrets/mysql_password.txt
echo -n "$DB_PASSWORD" > secrets/postgres_password.txt

echo "Setup complete!"
echo "Database username: $DB_USERNAME"
echo "Database password has been stored in Google Secret Manager and local files"
echo ""
echo "Next steps:"
echo "1. Configure Workload Identity for your Kubernetes cluster"
echo "2. Install External Secrets Operator"
echo "3. Deploy the application using the updated manifests"
echo ""
echo "See docs/SECRET_MANAGEMENT.md for detailed instructions"