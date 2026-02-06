# Git Workflow & Branching Strategy

## 1. Branching Model (GitFlow)

We follow a simplified GitFlow model:

- **`main`**: Production-ready code. Auto-deployed to the Production environment.
- **`develop`**: Integration branch for ongoing development. Auto-deployed to the Dev environment.
- **`feature/*`**: Feature branches created from `develop`. Merged back to `develop` via Pull Request (PR).
- **`hotfix/*`**: Hotfix branches created from `main`. Merged back to both `main` and `develop`.

## 2. Naming Conventions

- **Feature Branches**: `feature/tms-123-description` (where `tms-123` is the Jira/Issue ID)
- **Hotfix Branches**: `hotfix/tms-456-fix-login-error`
- **Commit Messages**: Follow [Conventional Commits](https://www.conventionalcommits.org/)
  - `feat: add user login`
  - `fix: resolve db connection timeout`
  - `docs: update deployment guide`
  - `chore: update dependencies`

## 3. Pull Request (PR) Process

1.  **Create Branch**: `git checkout -b feature/my-feature develop`
2.  **Commit & Push**: Commit changes locally and push to origin.
3.  **Open PR**: Create a Pull Request targeting `develop`.
4.  **Code Review**: At least one peer review is required.
5.  **CI Checks**: Ensure GitHub Actions / Jenkins pipeline passes.
6.  **Merge**: Squash and merge is recommended to keep history clean.

## 4. CI/CD Pipeline

The automated pipeline performs the following checks:
1.  **Build**: Maven compile and package.
2.  **Test**: Unit tests (and integration tests if applicable).
3.  **Docker**: Build Docker images and push to Aliyun Registry.
4.  **Deploy**:
    - Push to `develop` -> Deploy to K8s `tms-dev` namespace.
    - Push to `main` -> Deploy to K8s `tms-prod` namespace.

## 5. Environment Promotion

1.  **Dev**: Updates automatically on `develop` branch push.
2.  **Staging/Prod**: Updates automatically on `main` branch push (or via tagged releases `v1.0.0`).
