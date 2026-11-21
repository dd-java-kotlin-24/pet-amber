---
title: Overview
description: "Summary of in-progress or completed project."
order: 0
---

{% include ddc-abbreviations.md %}

## Page contents
{:.no_toc}

- ToC
{:toc}

## Summary

Pet Amber is a collaborative, community-driven emergency broadcast and search coordination platform designed to quickly reunite missing pets with their families. When a pet goes missing, every hour is critical; traditional physical flyers and disconnected social media posts often lead to delayed, fragmented, or conflicting information. Pet Amber solves this by combining a native Android client with a centralized Spring Boot cloud web service to mobilize neighborhood search parties in real time.

Pet owners can maintain registered pet profiles with photos and identifying characteristics, and immediately broadcast an urgent "Incident Report" alert complete with identifying traits and the exact last-seen GPS location. Nearby neighbors can join the alert's active "Squad" to follow the case and submit timestamped sightings with photos and direction of travel. By aggregating these community contributions in a central database, Pet Amber generates a chronological sighting timeline and breadcrumb trail that helps owners pinpoint their pet's movements and bring them home safely.

## Intended users and user stories

### Distressed Pet Owner
* As a pet owner, I want to maintain my pet's profile with photos, breed, and distinctive markings, so that if my pet escapes, I can immediately launch a search.
* As a pet owner, I want to broadcast an urgent Incident Report with my pet's name, last-seen GPS coordinates, and timestamp, so that nearby community members can immediately be on the lookout.
* As a pet owner, I want to view a chronological timeline and breadcrumb trail of all reported sightings, so that I can see the direction my pet is traveling and deploy search efforts effectively.
* As a pet owner, I want to mark an alert as resolved and publish a reunion update, so that search squad members know our pet is safe and their efforts are acknowledged.

### Neighborhood Volunteer / Search Squad Member
* As a neighborhood volunteer, I want to join the active Squad for a missing pet in my area, so that I receive updates on new sightings and actively assist in coordinating ground search efforts.
* As a volunteer, I want to see the active search perimeter on a map so that I know where my search efforts are most needed.

### Local Spotter / Good Samaritan
* As a local spotter who sees a stray animal, I want to quickly capture a photo, geotag my current GPS location, and record the animal's direction of travel, so that the owner receives an immediate, actionable lead.
* As a community member, I want to browse an interactive feed of active incident reports in my neighborhood, so that I stay informed about missing animals near my home or daily commute.

## Functionality

* **User Authentication & Identity:** Secure user sign-in via Google OAuth 2.0 / OpenID Connect, establishing a verified user profile across sessions without requiring custom password management.
* **Pet Profile Management (`PetId`):** Owners register pets with species, breed, distinctive color markings, collar details, microchip status, and a direct cloud storage photo URL.
* **Incident Report Broadcast (`IncidentReport`):** Guided creation flow allowing owners to launch an alert referencing their pet, retaining the pet name, and marking the initial last-seen GPS location and timestamp on a map.
* **Squad Mobilization (`Squad`):** A one-click "Join Squad" interaction that subscribes volunteers to an active incident report, tracking active responders.
* **Geotagged Sighting Submission (`Sighting`):** A streamlined form for spotters to log a sighting directly against an active incident report, incorporating device camera photos, device GPS coordinates, timestamp, direction of travel (e.g., North, Southeast), and contextual notes.
* **Dynamic Alert & Sighting Feeds:** Material Design lists displaying:
  * A searchable, status-filtered feed of active neighborhood Incident Reports.
  * A chronological breadcrumb timeline of sightings for any selected incident report.
* **Interactive Map / Breadcrumb Trail:** Visual display pinning the initial lost location alongside sequential community sighting markers.
* **Case Resolution & Reunion Status:** Ability for the pet owner to transition the alert state from `ACTIVE_SEARCH` to `REUNITED` or `CLOSED`, archiving the report while preserving historical data.

## Persistent data

All persistent application data is maintained centrally in a relational database (PostgreSQL) managed by Spring Data JPA on the backend server:

* **User Accounts (`user_profile`):** Stores Google subject identifier (`oauth_key`), display name, email address, profile avatar URL, and creation timestamp.
* **Pet Profiles (`pet_id`):** Represents registered pet identity and biological characteristics (species, breed, distinctive markings, collar details, microchip flag, primary photo storage URL, and foreign key to owner).
* **Incident Reports (`incident_report`):** Active or resolved missing pet cases, storing foreign key to `pet_id`, pet name copy, last-seen timestamp, last-seen GPS coordinates, last-seen address, lifecycle status (`ACTIVE_SEARCH`, `REUNITED`, `CLOSED`), and resolution notes.
* **Search Squads (`squad`):** Associative entity linking `user_profile` and `incident_report` with enrollment timestamp and active status, tracking community volunteers mobilized for a specific case.
* **Sightings (`sighting`):** Geotagged observation submitted by a spotter with foreign key reference to `incident_report`, foreign key to spotter `user_profile`, sighting timestamp, GPS coordinates, evidence photo URL, travel direction, and descriptive notes.

## Device/external services

### Client Device Platform Services
* **Camera API / Photo Picker:** Captures real-time camera photos of missing pets or spotter sightings, and accesses device storage for existing pet photos.
* **Location Services (FusedLocationProviderClient / GPS):** Automatically retrieves precise device latitude and longitude coordinates when reporting a last-seen point or a new sighting.

### External Cloud Services & APIs
* **Google Identity Services (OAuth 2.0 / OpenID Connect):** Authenticates users on the Android client and issues identity tokens validated by the Spring Boot backend.
* **Mapping & Geocoding Services (Google Maps SDK or OpenStreetMap):** Renders interactive map views, visualizes alert pins, and plots breadcrumb sighting trails.
* **Cloud Media Storage (e.g., Firebase Storage or Cloudinary):** Hosts uploaded pet profile images and sighting evidence photos referenced by the database.

## Stretch goals and possible enhancements

The following enhancements represent organic extensions to the core architecture, ordered from least to most complex:

1. **Local Offline Sighting Caching (Google Room ORM):** Cache reported sightings locally on the device via SQLite/Room so spotters in areas with intermittent cellular coverage can draft sightings that sync automatically once connectivity is restored.
2. **Radius-Based Proximity Push Notifications:** Utilize Firebase Cloud Messaging (FCM) to broadcast push notifications to users whose saved home radius or current location falls within 2–3 miles of a newly initiated Incident Report.
3. **Emergency Foster & Microchip Scanner Directory:** Allow community members to register special volunteer capabilities on their profile (e.g., holding a universal microchip scanner or offering temporary overnight foster care for animals found outside shelter hours).
4. **Real-Time Map Synchronization:** Integrate WebSocket or Server-Sent Events (SSE) to update the breadcrumb map and sighting count live on connected devices as new sightings are confirmed by the search squad.

## Database Entity-Relationship Diagram (ERD) & DDL

* [**Pet Amber Server ERD Specification (PDF)**](pdf/Pet_Amber_Server_ERD_Specification.pdf) — Complete 2-page specification covering relational schema matrices, multiplicity, 3NF multi-user cascade behaviors, and data dictionary.
* [**Executable PostgreSQL DDL Script**](sql/ddl.sql) — Clean executable database definition statements with check constraints, foreign keys, and indices.
* [**Visual Vector Diagram (SVG)**](img/erd.svg) | [**High-Resolution Diagram (PNG)**](img/erd.png)

### Visual Schema (Crow's Foot Notation)

![Pet Amber Server ERD](img/erd.svg)

### Mermaid ERD Source Code

```mermaid
erDiagram
  USER_PROFILE ||--o{ PET_ID : "owns (1 : 0..*)"
  PET_ID ||--o{ INCIDENT_REPORT : "involves (1 : 0..*)"
  USER_PROFILE ||--o{ SQUAD : "joins (1 : 0..*)"
  INCIDENT_REPORT ||--o{ SQUAD : "mobilizes (1 : 0..*)"
  INCIDENT_REPORT ||--o{ SIGHTING : "tracks (1 : 0..*)"
  USER_PROFILE ||--o{ SIGHTING : "spots (1 : 0..*)"

  USER_PROFILE {
    BIGINT user_profile_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    VARCHAR oauth_key UQ2 "Google sub NOT NULL, UNIQUE"
    VARCHAR display_name "NOT NULL"
    VARCHAR email UQ3 "NOT NULL, UNIQUE"
    VARCHAR avatar_url "NULL"
    VARCHAR phone_number "NULL"
    TIMESTAMPTZ created "NOT NULL DEFAULT CURRENT_TIMESTAMP"
  }
  PET_ID {
    BIGINT pet_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    BIGINT owner_id FK1 "REFERENCES user_profile (CASCADE)"
    VARCHAR pet_name "NOT NULL"
    VARCHAR species "NOT NULL"
    VARCHAR breed "NULL"
    VARCHAR color_markings "NOT NULL"
    VARCHAR collar_description "NULL"
    BOOLEAN is_microchipped "NOT NULL DEFAULT FALSE"
    VARCHAR photo_url "NULL (Cloud Storage Image)"
    TIMESTAMPTZ created "NOT NULL"
    TIMESTAMPTZ updated "NOT NULL"
  }
  INCIDENT_REPORT {
    BIGINT incident_report_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    BIGINT pet_id FK1 "REFERENCES pet_id (CASCADE)"
    VARCHAR pet_name "NOT NULL (Copy for historical integrity)"
    TIMESTAMPTZ last_seen_timestamp "NOT NULL"
    DOUBLE_PRECISION last_seen_latitude "NOT NULL"
    DOUBLE_PRECISION last_seen_longitude "NOT NULL"
    VARCHAR last_seen_address "NULL"
    VARCHAR status "NOT NULL (ACTIVE_SEARCH | REUNITED | CLOSED)"
    TEXT resolution_notes "NULL"
    TIMESTAMPTZ created "NOT NULL"
    TIMESTAMPTZ updated "NOT NULL"
  }
  SQUAD {
    BIGINT squad_id PK "IDENTITY"
    BIGINT user_id FK1 "REFERENCES user_profile (CASCADE, UQ1)"
    BIGINT incident_report_id FK2 "REFERENCES incident_report (CASCADE, UQ1)"
    TIMESTAMPTZ joined "NOT NULL DEFAULT CURRENT_TIMESTAMP"
    BOOLEAN is_active "NOT NULL DEFAULT TRUE"
  }
  SIGHTING {
    BIGINT sighting_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    BIGINT incident_report_id FK1 "REFERENCES incident_report (CASCADE)"
    BIGINT spotter_id FK2 "REFERENCES user_profile (RESTRICT)"
    VARCHAR photo_url "NULL (Evidence Image)"
    TIMESTAMPTZ sighting_timestamp "NOT NULL"
    DOUBLE_PRECISION latitude "NOT NULL"
    DOUBLE_PRECISION longitude "NOT NULL"
    VARCHAR location_description "NULL"
    VARCHAR direction "Enum: NORTH..STATIONARY"
    VARCHAR direction_notes "Free-form text"
    TEXT notes "NULL"
    TIMESTAMPTZ created "NOT NULL"
  }
```
