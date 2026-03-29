# Kociarnia.fun

## Project Overview

Welcome to **Kociarnia**, my personal digital workshop! This repository is a monorepo housing a collection of web-based
projects, serving as a central hub and navigator for my applications, ranging from simple tools to complex, real-time
gaming systems.

The crown jewel of this workshop is **ChaosChess** - a platform designed for those who want to experience chess without
the burden of endless theory, focusing instead on unpredictable variants and multi-team chaos.

The project is hosted and available at [kociarnia.fun](https://kociarnia.fun/).

## Project Structure & Architecture

The project is designed with a clear separation between server-side logic and the client interface, utilizing a modular
approach for better scalability and code organization.

### Backend (Java 21 / Spring Boot 4)

The backend is built as a multi-module Maven project, allowing for high maintainability and decoupling of features:

* **`runner`**: The main entry point of the Spring Boot application. It handles the bootstrap process, manages
  environment-specific properties, and orchestrates the integration of all other modules.
* **`core`**: The security and infrastructure foundation. It houses **Spring Security** configurations, stateless **JWT**
  authentication, optional **Google OAuth** login flow, user management, and global error handling strategies.
* **`chaos-chess`**: The dedicated module for game mechanics and real-time interaction.
    * **`core` package**: Pure, framework-agnostic Java logic responsible for board geometry, move validation, and
      complex team turn rotations.
    * **`server` package**: The Spring-powered layer that manages **WebSockets**, lobby lifecycles, and bi-directional
      game synchronization.

### Frontend (Angular 21)

The client-side application serves as the unified hub for the "Kociarnia" ecosystem:

* **`frontend`**: A modern Angular application utilizing **Signals** for reactive state management. It acts as the main
  project navigator, handles standard and Google-based authentication flows, and houses the responsive multiplayer chess
  interface. Served via **Nginx**, which also acts as a Reverse Proxy for the backend API.

## Featured Projects

### ChaosChess (Current Flagship)

* **Variants:** Support for multiple board types and team counts beyond standard 1v1.
* **Real-time Interaction:** Live lobbies with chat, move synchronization, and game state management (draws,
  resignations, and "undo" requests).
* **Team Dynamics:** Unique turn rotations based on team order, allowing for cooperative or chaotic gameplay.
* **Mobile-First:** Fully responsive design with future PWA support for offline access.

## Authentication

The application supports:

* standard JWT-based authentication
* optional Google OAuth login

Google login can be disabled by leaving the Google OAuth environment variables unset or using the placeholder values
from `.env.example`.

### Kociarnia Features (Upcoming)

* **Daily Cat:** Fresh cat content delivered daily with possibilities for liking, commenting, and saving favorites.
* **Cat Reactions:** Searchable database of cat reactions filtered by tags and popularity.
* *(More modules planned for integration...)*

## Tech Stack

| Layer         | Technologies                                               |
|:--------------|:-----------------------------------------------------------|
| **Backend**   | Java 21, Spring Boot 4.1.0-M1, Spring Security, JWT, Maven |
| **Frontend**  | Angular 21, TypeScript, RxJS, Nginx                        |
| **Real-time** | WebSockets                                                 |
| **Databases** | PostgreSQL, H2 (Testing)                                   |
| **DevOps**    | Docker, Docker Compose                                     |

## Deployment

### Prerequisites

- Docker and Docker Compose are required. If not installed,
  download: [Docker Desktop](https://docs.docker.com/get-started/get-docker/)

### Setup & Launch

1. **Clone the repository:**
   ```bash
   git clone https://github.com/DamianFryc089/kociarnia-fs
   ```
2. **Environment Setup:**
   ```bash
   cp .env.example .env
   ```
   Configure Google OAuth only if you want Google login enabled:
   - `GOOGLE_CLIENT_ID`
   - `GOOGLE_CLIENT_SECRET`
   - `GOOGLE_REDIRECT_URI`
3. **Run with Docker:**
   ```bash
   docker-compose up --build
   ```

### Access Points

| Component       | URL                         | 
|:----------------|:----------------------------|
| **Frontend**    | `http://localhost`          |
| **Backend API** | `http://localhost:8080/api` | 

---
*Created by Damian Fryc*
