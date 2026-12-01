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

Pet Amber is a collaborative, community-driven emergency broadcast and sighting coordination platform designed to quickly reunite missing pets with their families. When a pet goes missing, every hour is critical; traditional physical flyers and disconnected social media posts often lead to delayed, fragmented, or conflicting information. Pet Amber solves this by combining a native Android client with a centralized Spring Boot cloud web service to alert nearby community members in real time.

Pet owners can broadcast an urgent missing-pet **Alert** complete with identifying photos, distinctive traits, and the exact last-seen GPS location. Nearby community members can browse active neighborhood alerts and submit timestamped **Sightings** with evidence photos and direction of travel. By aggregating these community contributions in a central database, Pet Amber generates a chronological sighting timeline and breadcrumb trail that helps owners pinpoint their pet's movements and bring them home safely.

## Intended users and user stories

### Distressed Pet Owner
* As a pet owner, I want to broadcast an urgent Pet Amber Alert with my pet's photo, breed, distinctive markings, and last-seen GPS coordinates, so that nearby community members can immediately be on the lookout.
* As a pet owner, I want to view a chronological timeline and breadcrumb trail of all reported sightings, so that I can see the direction my pet is traveling and deploy search efforts effectively.
* As a pet owner, I want to mark an alert as resolved and publish a reunion update, so that the community knows our pet is safe.

### Neighborhood Community Member
* As a community member, I want to browse an interactive feed of active Pet Amber alerts near my location, so that I stay informed about missing animals around my home or daily commute.
* As a community member, I want to filter active alerts by status and view pet details, so that I can quickly recognize a lost animal if I encounter one.

### Local Spotter / Good Samaritan
* As a local spotter who sees a stray animal, I want to quickly capture a photo, geotag my current GPS location, and record the animal's direction of travel, so that the owner receives an immediate, actionable lead.

## Functionality

* **User Authentication & Identity:** Secure user sign-in via Google OAuth 2.0 / OpenID Connect, establishing a verified user profile across sessions with optional home/search coordinates (`latitude`, `longitude`).
* **Missing-Pet Alert Creation (`Alert`):** Guided creation flow allowing owners to upload pet photos, set species, breed, distinctive color markings, collar details, microchip status, and mark the initial last-seen GPS location and timestamp on a map.
* **Geotagged Sighting Submission (`Sighting`):** A streamlined form for spotters to log a sighting directly against an active alert, incorporating device camera photos, device GPS coordinates, timestamp, direction of travel (e.g., North, Southeast), and contextual notes.
* **Dynamic Alert & Sighting Feeds:** Material Design lists displaying:
  * A searchable, status-filtered feed of active neighborhood Pet Amber alerts.
  * A chronological breadcrumb timeline of sightings for any selected alert.
* **Interactive Map / Breadcrumb Trail:** Visual display pinning the initial lost location alongside sequential community sighting markers.
* **Case Resolution & Reunion Status:** Ability for the pet owner to transition the alert state from `ACTIVE_SEARCH` to `REUNITED` or `CLOSED`, archiving the alert while preserving historical data.

## Persistent data

All persistent application data is maintained centrally in a relational database (PostgreSQL) managed by Spring Data JPA on the backend server (3 entities, strict 3NF, `1 : 0..*` relationships):

* **User Accounts (`user_profile`):** Stores Google subject identifier (`oauth_key`), display name, email address, profile avatar URL, optional phone number, optional non-unique coordinates (`latitude`, `longitude`), and creation timestamp.
* **Missing-Pet Alerts (`alert`):** Stores foreign key to owning user (`owner_id`), pet name, species, breed, distinctive color markings, collar details, microchip flag, primary photo URL, last-seen timestamp, last-seen GPS coordinates, last-seen address, lifecycle status (`ACTIVE_SEARCH`, `REUNITED`, `CLOSED`), and resolution notes.
* **Sightings (`sighting`):** Geotagged observation submitted by a spotter with foreign key reference to `alert`, foreign key to spotter `user_profile`, sighting timestamp, GPS latitude and longitude, evidence photo URL, travel direction, and descriptive notes.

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
2. **Radius-Based Proximity Push Notifications:** Utilize Firebase Cloud Messaging (FCM) to broadcast push notifications to users whose saved coordinates fall within 2–3 miles of a newly initiated Pet Amber alert.
3. **Emergency Foster & Microchip Scanner Directory:** Allow community members to register special volunteer capabilities on their profile (e.g., holding a universal microchip scanner or offering temporary overnight foster care for animals found outside shelter hours).
4. **Real-Time Map Synchronization:** Integrate WebSocket or Server-Sent Events (SSE) to update the breadcrumb map and sighting count live on connected devices as new sightings are logged.

## Database Entity-Relationship Diagram (ERD) & DDL

* [**Pet Amber Server ERD Specification (PDF)**](pdf/Pet_Amber_Server_ERD_Specification.pdf) — Complete 2-page specification covering relational schema matrices, multiplicity, 3NF multi-user cascade behaviors, and data dictionary.
* [**Executable PostgreSQL DDL Script**](sql/ddl.sql) — Clean executable database definition statements with check constraints, foreign keys, and indices.
* [**Visual Vector Diagram (SVG)**](img/erd.svg) | [**High-Resolution Diagram (PNG)**](img/erd.png)

### Visual Schema (Crow's Foot Notation)

![Pet Amber Server ERD](img/erd.svg)

### Mermaid ERD Source Code

```mermaid
erDiagram
  USER_PROFILE ||--o{ ALERT : "owns (1 : 0..*)"
  ALERT ||--o{ SIGHTING : "tracks (1 : 0..*)"
  USER_PROFILE ||--o{ SIGHTING : "spots (1 : 0..*)"

  USER_PROFILE {
    BIGINT user_profile_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    VARCHAR oauth_key UQ2 "Google sub NOT NULL, UNIQUE"
    VARCHAR email UQ3 "NOT NULL, UNIQUE"
    VARCHAR display_name "NOT NULL"
    VARCHAR avatar_url "NULL"
    VARCHAR phone_number "NULL"
    DOUBLE_PRECISION latitude "NULL (non-unique)"
    DOUBLE_PRECISION longitude "NULL (non-unique)"
    TIMESTAMPTZ created "NOT NULL DEFAULT CURRENT_TIMESTAMP"
  }
  ALERT {
    BIGINT alert_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    BIGINT owner_id FK1 "REFERENCES user_profile (CASCADE)"
    VARCHAR pet_name "NOT NULL"
    VARCHAR species "NOT NULL"
    VARCHAR breed "NULL"
    VARCHAR color_markings "NOT NULL"
    VARCHAR collar_description "NULL"
    BOOLEAN is_microchipped "NOT NULL DEFAULT FALSE"
    VARCHAR photo_url "NULL (Cloud Storage Image)"
    TIMESTAMPTZ last_seen_timestamp "NOT NULL"
    DOUBLE_PRECISION last_seen_latitude "NOT NULL"
    DOUBLE_PRECISION last_seen_longitude "NOT NULL"
    VARCHAR last_seen_address "NULL"
    VARCHAR status "NOT NULL (ACTIVE_SEARCH | REUNITED | CLOSED)"
    TEXT resolution_notes "NULL"
    TIMESTAMPTZ created "NOT NULL"
    TIMESTAMPTZ updated "NOT NULL"
  }
  SIGHTING {
    BIGINT sighting_id PK "IDENTITY"
    UUID external_key UQ1 "NOT NULL, UNIQUE"
    BIGINT alert_id FK1 "REFERENCES alert (CASCADE)"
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
