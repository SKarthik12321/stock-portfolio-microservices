# ================================================================
# STOCK PORTFOLIO MICROSERVICES — COMPLETE GIT COMMANDS
# Run each block IN ORDER in your IntelliJ terminal
# ================================================================


# ── STEP 1: LINK TO YOUR GITHUB REPO ────────────────────────────
# (This matches exactly what GitHub shows you after creating a repo)

echo "# Stock-Portfolio-Microservices" >> README.md
git init
git add README.md
git commit -m "docs: add project README"
git branch -M main
git remote add origin https://github.com/SKarthik12321/Stock-Portfolio-Microservices.git
git push -u origin main


# ── STEP 2: DEV BRANCH — full project structure ─────────────────

git checkout -b dev
git add .
git commit -m "config: initial project structure — all modules, pom files, config server, dockerfiles, docker-compose"
git push -u origin dev


# ── STEP 3: INFRA FEATURE BRANCH ────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/infra-services
git add config-server/ eureka-server/ api-gateway/
git commit -m "feat: add infra services — config-server, eureka-server, api-gateway with JWT filter"
git push -u origin feature/infra-services

# GitHub: create PR  feature/infra-services → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 4: AUTH SERVICE ────────────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/auth-service
git add services/auth-service/
git commit -m "feat: add auth-service — JWT register/login/refresh/logout, BCrypt, RabbitMQ UserRegistered event"
git push -u origin feature/auth-service

# GitHub: create PR  feature/auth-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 5: USER SERVICE ────────────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/user-service
git add services/user-service/
git commit -m "feat: add user-service — profile CRUD, preferences, soft delete"
git push -u origin feature/user-service

# GitHub: create PR  feature/user-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 6: PORTFOLIO SERVICE ───────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/portfolio-service
git add services/portfolio-service/
git commit -m "feat: add portfolio-service — portfolio and holdings CRUD, gain/loss calc, Feign to price-fetcher"
git push -u origin feature/portfolio-service

# GitHub: create PR  feature/portfolio-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 7: PRICE FETCHER SERVICE ───────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/price-fetcher-service
git add services/price-fetcher-service/
git commit -m "feat: add price-fetcher-service — Redis cache, scheduled cron refresh, RabbitMQ PriceUpdated event"
git push -u origin feature/price-fetcher-service

# GitHub: create PR  feature/price-fetcher-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 8: ALERT SERVICE ───────────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/alert-service
git add services/alert-service/
git commit -m "feat: add alert-service — alert CRUD, Strategy pattern, RabbitMQ PriceUpdated consumer, AlertTriggered publisher"
git push -u origin feature/alert-service

# GitHub: create PR  feature/alert-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 9: NOTIFICATION SERVICE ────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/notification-service
git add services/notification-service/
git commit -m "feat: add notification-service — RabbitMQ consumers for all events, JavaMail, DLQ config, notification log"
git push -u origin feature/notification-service

# GitHub: create PR  feature/notification-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 10: REPORT SERVICE ─────────────────────────────────────

git checkout dev
git pull origin dev
git checkout -b feature/report-service
git add services/report-service/
git commit -m "feat: add report-service — PDF export iText, Excel export Apache POI, Factory pattern, Feign to portfolio"
git push -u origin feature/report-service

# GitHub: create PR  feature/report-service → dev  then merge
git checkout dev
git pull origin dev


# ── STEP 11: MERGE dev → main (when fully stable) ───────────────

# GitHub: create PR  dev → main
# Requires 1 approval (set in branch protection rules)
# After merge:
git checkout main
git pull origin main


# ================================================================
# DAILY WORKFLOW — every day without exception
# ================================================================

git checkout dev
git pull origin dev
git checkout feature/your-service-name
git merge dev

# write code, then:
git add .
git commit -m "feat: describe what you added or fixed"
git push origin feature/your-service-name

# when feature complete → open PR on GitHub: feature/X → dev


# ================================================================
# DOCKER COMMANDS
# ================================================================

# Build and start everything:
docker-compose up --build

# Start without rebuilding:
docker-compose up

# Stop and remove containers (keep volumes):
docker-compose down

# Stop and remove containers AND volumes (clean slate):
docker-compose down -v

# View logs for a specific service:
docker-compose logs -f auth-service
docker-compose logs -f portfolio-service

# Rebuild only one service:
docker-compose up --build auth-service

# Check running containers:
docker ps


# ================================================================
# VERIFY EVERYTHING IS UP
# ================================================================

# Config Server:   http://localhost:8888/application/default
# Eureka:          http://localhost:8761
# RabbitMQ UI:     http://localhost:15672   (guest / guest)
# Swagger UI:      http://localhost:8080/swagger-ui.html
# API Gateway:     http://localhost:8080/actuator/health


# ================================================================
# BRANCH PROTECTION — set on GitHub after pushing
# Settings → Branches → Add rule
#
# main:
#   Require pull request before merging      [x]
#   Require approvals: 1                     [x]
#   Dismiss stale reviews                    [x]
#   Require conversation resolution          [x]
#   Do not allow bypassing                   [x]
#
# dev:
#   Require pull request before merging      [x]
#   Required approvals: 0
# ================================================================


# ================================================================
# COMMIT MESSAGE FORMAT
# feat:     new feature or endpoint
# fix:      bug fix
# refactor: restructure without behaviour change
# config:   yml, properties, docker changes
# docs:     README or documentation only
# test:     test classes only
# ================================================================
