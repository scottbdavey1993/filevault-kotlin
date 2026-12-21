
terraform {
  required_providers {
    google = {
      source = "hashicorp/google"
    }
  }
}

provider "google" {
  project = "neon-camp-518010-a5"
  region  = "europe-west2"
}

# Import the existing Artifact Registry repository.
resource "google_artifact_registry_repository" "filevault" {
  project         = "neon-camp-518010-a5"
  location        = "europe-west2"
  repository_id   = "filevault-images"
  format          = "DOCKER"
  description     = "FileVault Docker images"
  deletion_policy = "ABANDON"
}

import {
  to = google_artifact_registry_repository.filevault

  id = "projects/neon-camp-518010-a5/locations/europe-west2/repositories/filevault-images"
}

# Enable the APIs needed by GKE.
resource "google_project_service" "compute" {
  project            = "neon-camp-518010-a5"
  service            = "compute.googleapis.com"
  disable_on_destroy = false
}

resource "google_project_service" "container" {
  project            = "neon-camp-518010-a5"
  service            = "container.googleapis.com"
  disable_on_destroy = false
}

# Create a managed Kubernetes cluster.
resource "google_container_cluster" "filevault" {
  name             = "filevault-gke"
  location         = "europe-west2"
  enable_autopilot = true

  deletion_protection = false

  depends_on = [
    google_project_service.compute,
    google_project_service.container
  ]

  private_cluster_config {
    enable_private_nodes    = true
    enable_private_endpoint = false
  }
}

resource "google_project_iam_member" "gke_artifact_registry_reader" {
  project = "neon-camp-518010-a5"
  role    = "roles/artifactregistry.reader"
  member  = "serviceAccount:451213715040-compute@developer.gserviceaccount.com"
}
