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

## Use Cases

| Use case | Primary actor | Preconditions | Trigger | Extensions | Success outcome | Main success scenario |
|---|---|---|---|---|---|---|
| Create a Profile | User | The user is creating a new account. | The user submits sign-up information. | Invalid or incomplete information is rejected; the user stays on the sign-up view and is warned. | The account and initial profile are created. | The user enters credentials; the system validates them, saves account and profile information, persists the user locally, and opens the personal profile. |
| Sign Up | User | An account with the chosen username does not already exist. | The user clicks **Sign Up**. | Invalid information (including invalid email or mismatched passwords) is rejected with a warning; the user remains on the current view. | A new account is created. | The user enters credentials; the system validates the information, saves the account, persists the user locally, and redirects to the personal profile. |
| Log In | User | The user is not logged in and has an account. | The user clicks **Log In**. | Incorrect credentials are rejected with a warning. A forgotten-password request opens password recovery. | The user is logged in. | The user enters credentials and submits; the system verifies them, persists the user locally, and opens the home page. |
| Log Out | User | The user is logged in. | The user clicks **Log Out**. | — | The user is logged out of the local software. | The system clears the persisted local user session and redirects to the landing screen. |
| Join an Organization | User | The user has been invited to an organization. | The user enters an organization invite code. | An invalid code is rejected with an error and the use case ends. | The user becomes a member of the organization. | The system validates the invite code, accepts or rejects the user, and on success opens the organization home space. |
| Fill Questionnaire | User | The user has signed up and joined an organization. | The user proceeds to the questionnaire after joining. | — | The user's questionnaire answers are saved. | The user completes the questionnaire and the system saves the answers. |
| View Profile | User | The user's own profile or the profile being viewed exists. | The user clicks a profile picture. | When viewing their own profile, the user can navigate to profile sections to edit them. | The user can view profile, organization, department, and questionnaire details. | The system opens the selected user's profile page. |
| Edit Profile | User | The user has a profile and is viewing their own profile. | The user chooses **Edit Profile**. | A blank required prompt produces an error message. | The profile changes are saved. | The user edits profile answers and selects **Save**; the system saves the profile information. |
| Suggest a Match | Matching System | User X exists in organization Y. | The system requests suggestions while the user browses potential matches. | — | A list of potential matches is returned to the system. | The matching system finds potential matches using its algorithm and returns them. |
| Update Match Data | System | Users A and B have profiles and completed questionnaires. | Both users select **Yes** on each other's profiles. | — | The users appear in each other's Matches. | A selects **Yes** on B; the system adds B to A's outgoings and A to B's incomings and saves. B selects **Yes** on A; the system adds A to B's outgoings and B to A's incomings, checks for reciprocal interest, then saves both users in each other's collisions. |
| View Matches | User | The user has created a profile. | The user clicks **Matches**. | If there are no matches, display **No matches** instead of user profiles. | The user can view profiles of matched users. | The system displays the user's existing matches. |
| Show Home Page | System | The user is logged in. | The application starts for the logged-in user. | If the user is not in an organization, redirect to a placeholder page. | The home page is displayed. | The system obtains user and organization information and potential matches, constructs the home page, and displays it. |
| Create Organization | User | The user is logged in. | The user selects **Create Organization**. | If the user cancels, return to the home page and end the use case. | An organization is created and the user is assigned as its admin. | The system opens the organization form; the user enters details and submits; the system creates the organization, assigns the user as admin, and returns to the home page. |
| Edit Organization | User | The user is logged in as an organization admin. | The user selects **Edit Organization**. | If the user cancels, return to the home page and end the use case. | The organization details are updated. | The user edits and submits organization details; the system validates and saves the changes, then returns to the home page. |
| Spotify Authorization | User | The user has created an account. | The user clicks **Log In with Spotify**. | — | The user's Spotify information is saved and the user proceeds to the MainPage. | The system redirects the user to Spotify; after successful authorization, it saves Spotify information and opens the MainPage. |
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
| Jasmine | Update Matches |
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
5. There is an imaginary User who we have already set up to have one match if you would like to explore matches without creating multiple acounts (although feel free to create your own account as well) -> *username: BackSong password: ReadingStrainSalary*
6. In addition, a **very important note** is that you must use the Spotify account when redirected to spotifylogin page, this is because we are operating as an organization that is 'not real' and cannot pay for additional functionality than a select 5-10 separate Spotify users -> *email: othershreya05@gmail.com password: OMGCSC207!!!*

---

## Notes

- This project assumes that all users are using the app with intentions to make friends and act ethically!
