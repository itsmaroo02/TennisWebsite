# Tennis Club Site

**Rosie Neuman Jones - 20057675**

**GitHub Repo: https://github.com/itsmaroo02/TennisWebsite**


## Project Overview

The aim of this website is to provide tennis club administrators with a way to manage bookings, 
members, and coaches. Admins can view, add, edit and delete records through the website. 

The website also includes a public homepage where visitors can learn about the club, along with a login page 
for admin. Only admins can access the management features and make changes.


## Technologies Used

- Java - Main programming language
- Spring Boot - Application framework
- Thymeleaf - Used to create the website pages
- Spring Data JPA - Used for database access and managing entities
- PostgreSQL - Database used for storing website information
- HTML & CSS - Used for page structure and styling
- JavaScript - Used for webpage functionality
- Font Awesome - Used for icons
- Maven - Used for project dependencies and building the application
- Spring Security - Used for authentication and access control
- JUnit & Mockito - Used for testing
- Git - Used for version control


## Features

### Homepage and Login

- Public homepage with welcoming, inviting feel for potential members.
- Admin login with restricted access to management features.

### Booking Management

- View, add, edit, and delete bookings (with deletion rules).
- Can create matches (Singles, Doubles & Mixed Doubles), practice and private sessions.
- Rules for matches (Singles must have two players, doubles must have 4, and mixed must have two of each gender).
- Practice sessions can have up to four players.
- Private sessions have coaches assigned.
- Filter options for all, past and upcoming booking dates.

### Member Management

- View, add, edit, and delete members (only if members have made no bookings).
- Set members as active or inactive (bookings can only be made with active members).
- Filter options by status (active / inactive).

### Coach Management

- View, add, edit and delete coaches (only if coaches are not assigned to bookings).

### REST API (Bookings)

- REST API implemented for retrieving, creating, updating, and deleting bookings.


## Database Setup

This website uses a PostgreSQL database called tennis_club_site.

Instructions to set up the database: 
1. Install and open PostgreSQL.
2. Create a database called tennis_club_site.
3. If necessary, update the username and password in application.yaml.
4. Make sure the ADMIN_PASSWORD environment variable is configured before starting the application.

Hibernate is used to automatically create and update the database when the application starts.

### Admin Account

The initial administrator account is automatically created when the application starts,
if one doesn't already exist.

The default admin username is admin. The initial password is set using the ADMIN_PASSWORD
environment variable. This can be configured through Menu -> Run -> Edit Configurations.

Changing the environment variable after the account has been created won't change the existing password.


## Installation and Running Instructions

1. Open the project in IntelliJ IDEA.
2. Make sure the database has been created in PostgreSQL.
3. Configure the required fields in application.yaml.
4. Set the ADMIN_PASSWORD environment variable in the run configurations to your chosen initial administrator password. It should look something like this: ADMIN_PASSWORD=your_password.
5. Allow Maven to download and install the project dependencies required by the application. 
6. Run the TennisClubSiteApplication main class.
7. Open your browser and navigate to http://localhost:8080.


## System Requirements

You will need the following installed before running the project

1. Java 21
2. IntelliJ IDEA
3. PostgreSQL
4. Maven (Or Maven wrapper)


## Testing

The application was tested using a combination of automated and manual testing.

- JUnit and Mockito were used to test the booking and member services.
- REST API endpoints were tested using a .http test file, including GET, POST, PUT and DELETE requests.
- Manual testing was used on the homepage, login, booking management, member management and coach management features.
- Login and access restrictions were tested to ensure that only admins can access management features.
