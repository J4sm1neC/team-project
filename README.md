# Project Name

Coffee with Coworkers

## Team Information

### Team Members
- Jasmine Chen
- Ellicia Mak
- Shreya Rajesh
- Jack Tang

---

## Project Description


### Domain

Social

Many employees at large organizations struggle to make friends with/get to know their coworkers— especially when working remotely, or being newly hired. This application allows users to connect with fellow colleagues, promoting a welcoming environment and productive workplace. Connecting colleagues over shared interests and a cup of coffee!


## User Stories

### User Story 1

As a lonely employee, I want to know which of my coworkers share interests with me through viewing their profiles

### User Story 2

As a user, I want to create and to be able to create and edit a profile that adequately represents my character

### User Story 3

As a remote employee, I want to connect with my colleagues digitally through joining an organization to feel more included in the workplace.

### User Story 4

As a manager, I want to prevent workers in direct power imbalances from being friends, and for similar coworkers to become friends through a matching and filtering system.

### User Story 5

As an organization, I want to facilitate collaboration between employees by allowing them to sign up for this program

---

## Use Cases 1
Core
### Use Case 2
Edit User Profile
### Use Case 3
Fill Questionnnaire
### Use Case 4
Join Organization
### Use Case 5
Login
### Use Case 6
Logout
### Use Case 7
Matching System
### Use Case 8
Sign Up
### Use Case 9
Spotify Authorization
### Use Case 10
Suggest
### Use Case 11
Update Match Data
### Use Case 12
View Homepage
### Use Case 13
View User Data
---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Jasmine | Sign Up |
| Jasmine | Log In |
| Jasmine | Log Out |
| Shreya | Join Organization |
| Jack | Core |
| Jasmine | Edit User Profile |
| Jasmine | Fill Questionnaire |
| Jack | Suggest Matches |
| Ellicia | View Home Page |
| Ellicia/Jack | Spotify Authorization |
| Jack | Update Matches |
| Jasmine | View User Data |
| Jack | Matching System |

---

## Entities

### Entity 1
User

### Entity 2
User Profile

### Entity 3
Organization

### Entity 4
Department

---

## API Usage

**API Name:**
Spotify API
**Documentation:**
https://developer.spotify.com/documentation/web-api
https://developer.spotify.com
**How it is used in the program:**
The Spotify API is used in our program to connect users over shared interests, we fetch their data from Spotify (i.e. Top Genre, Top Artist, Top Song...), we then use this data in order to improve our matching efficiency through matching users with similar listening data!

---

## Design Diagrams

### UML Class Diagram

Paths for the most important UML Diagrams are below!:

/team-project/output/MatchingSystem.puml
/team-project/output/Suggest.puml
/team-project/output/UseCases.puml

---

## How to Run

1. Install JDK 11 or later and Maven.
2. The project-root `database.properties` provides the shared PostgreSQL demo database settings, so no
   database environment variables are needed for the provided setup. 
3. The Spotify client ID is included in the app. The app uses PKCE and does not need a client secret.
4. Run LandingPage!
5. There is an imaginary User who we have already set up to have one match if you would like to explore matches without creating multiple acounts -> username: BackSong password: ReadingStrainSalary

---

## Notes

- This project assumes that all users are using the app with intentions to make friends and act ethically!
