# Pet Amber

## Summary
Pet Amber is a community‑driven lost & found pet alert and sighting coordination platform. It provides an Android client for pet owners and rescuers, backed by a Spring Boot Kotlin server with a PostgreSQL 3NF database. The backend models three core entities:

- **UserProfile** – stores user information and preferences.  
- **Alert** – represents a lost or found pet notification.  
- **Sighting** – records a reported sighting of a pet linked to an alert.

## Architecture & Documentation
- **Documentation index:** [docs/index.md](docs/index.md)  
- **Entity‑Relationship Diagram (PDF):** [docs/pdf/Pet_Amber_Server_ERD_Specification.pdf](docs/pdf/Pet_Amber_Server_ERD_Specification.pdf)  
- **Database schema (DDL):** [docs/sql/ddl.sql](docs/sql/ddl.sql)  
- **ERD image:** ![ERD](docs/img/erd.svg)

## Credits, Copyright, and License
**Authors:** Roman Tissera, Kristen Ekedal  
**Program:** Deep Dive Coding Java & Kotlin Bootcamp, CNM Ingenuity  

© 2026 Roman Tissera and Kristen Ekedal. All rights reserved.  
This project is licensed under the **MIT License** – see the `LICENSE` file for details.