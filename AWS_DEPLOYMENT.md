# AWS Deployment Guide for E-Commerce REST API

This guide provides step-by-step production deployment instructions for the Spring Boot E-Commerce REST API on **Amazon Web Services (AWS)** using **AWS EC2**, **AWS RDS (PostgreSQL)**, and **Docker**.

---

## Architecture Overview

```
Client / Frontend (HTTPS)
        │
        ▼
AWS EC2 Security Group (Ports 80, 443)
        │
        ▼
Nginx Reverse Proxy (SSL Termination - Certbot)
        │
        ▼
Docker Container: Spring Boot API (Port 8080)
        │
        ▼
AWS RDS PostgreSQL Instance (Port 5432)
```

---

## 1. AWS RDS PostgreSQL Database Setup

1. Open AWS Management Console and navigate to **Amazon RDS**.
2. Click **Create Database**.
3. Choose Engine type: **PostgreSQL** (version 16 or latest supported).
4. Templates: Select **Free Tier** or **Production**.
5. DB instance identifier: `ecommerce-db-instance`.
6. Master username: `dbadmin`.
7. Master password: Generate a secure 24+ character password.
8. DB Name under Initial database name: `ecommerce_prod_db`.
9. VPC Security Group: Create a new Security Group named `rds-ecommerce-sg`.
10. Click **Create Database**. Once available, copy the **Endpoint Endpoint URL** (e.g., `ecommerce-db-instance.xxxxxx.us-east-1.rds.amazonaws.com`).

---

## 2. AWS EC2 Instance Setup

1. Navigate to **Amazon EC2** -> **Launch Instance**.
2. AMI: **Ubuntu Server 22.04 LTS (HVM), SSD Volume Type**.
3. Instance Type: `t3.micro` (Free tier) or `t3.small` / `t3.medium`.
4. Key Pair: Select or create an SSH key pair (`ecommerce-key.pem`).
5. Network Settings (Security Group `ec2-ecommerce-sg`):
   - Allow SSH (Port 22) from your IP
   - Allow HTTP (Port 80) from `0.0.0.0/0`
   - Allow HTTPS (Port 443) from `0.0.0.0/0`
   - Custom TCP (Port 8080) optional if testing directly.
6. Launch Instance and obtain your **Public IPv4 Address**.

---

## 3. RDS Security Group Rules

1. Go to RDS Instance -> Connectivity & Security -> Click attached Security Group (`rds-ecommerce-sg`).
2. Add Inbound Rule:
   - Type: **PostgreSQL (5432)**
   - Source: Select **Custom** -> Search and select your EC2 Security Group (`ec2-ecommerce-sg`).
   *This ensures only your EC2 application server can talk to the RDS database.*

---

## 4. EC2 Server Provisioning & Docker Installation

Connect to your EC2 instance via SSH:
```bash
ssh -i "ecommerce-key.pem" ubuntu@<YOUR_EC2_PUBLIC_IP>
```

Install Docker and Docker Compose:
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker ubuntu
newgrp docker
```

---

## 5. Environment Variables Configuration

Create an environment file `/home/ubuntu/.env` on the EC2 instance (never commit secrets to version control):

```bash
cat << 'EOF' > /home/ubuntu/.env
SPRING_PROFILES_ACTIVE=prod
SERVER_PORT=8080
DATABASE_URL=jdbc:postgresql://ecommerce-db-instance.xxxxxx.us-east-1.rds.amazonaws.com:5432/ecommerce_prod_db
DATABASE_USERNAME=dbadmin
DATABASE_PASSWORD=YourSecureRDSPasswordHere
JWT_SECRET=YourSuperSecret64CharacterBase64KeyHere1234567890abcdef
JWT_EXPIRATION=86400000
CORS_ALLOWED_ORIGINS=https://yourdomain.com
ENABLE_SWAGGER=true
EOF
```

---

## 6. Docker Deployment

Clone your repository to EC2 and build/run:

```bash
cd /home/ubuntu
git clone <YOUR_GIT_REPOSITORY_URL> e_commerce
cd e_commerce

# Build and run application container with env file
docker build -t ecommerce-api:latest .
docker run -d \
  --name ecommerce-api \
  --restart always \
  --env-file /home/ubuntu/.env \
  -p 8080:8080 \
  ecommerce-api:latest
```

Check container health and logs:
```bash
docker ps
docker logs -f ecommerce-api
```

---

## 7. Reverse Proxy & SSL Setup (Nginx + Let's Encrypt)

Install Nginx and Certbot:
```bash
sudo apt install -y nginx certbot python3-certbot-nginx
```

Configure Nginx reverse proxy `/etc/nginx/sites-available/ecommerce`:
```nginx
server {
    listen 80;
    server_name api.yourdomain.com;

    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Enable site & get SSL certificate:
```bash
sudo ln -s /etc/nginx/sites-available/ecommerce /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
sudo certbot --nginx -d api.yourdomain.com
```

---

## 8. AWS Production Verification Checklist

- [x] Application responds at `https://api.yourdomain.com/swagger-ui/index.html`
- [x] Database connections route securely over VPC to RDS
- [x] Secrets stored exclusively in EC2 environment variables
- [x] Non-root user inside Docker container
- [x] Password hashing using BCrypt
- [x] Stateless JWT authentication active
