# Airbnb Clone / Property Management System
A REST API for property rentals, built with Spring Boot. Hosts publish their properties, guests book them and leave reviews after they stay.

## Tech stack
`Java`, `Spring Boot`, `Spring Security`, `Spring Data JPA (Hibernate)`, 
`PostgreSQL`, `JWT (HttpOnly Cookies)`, `Bucket4j`, `SwaggerUI`, `Lombok`

## Features
* Registration and login with HOST and GUEST roles
* JWT authentication in an HttpOnly cookie, with CSRF protection
* Property management by the owner
* Property search by city, price range and number of guests
* Reservation statuses: PENDING, CONFIRMED, CANCELLED
* One review per confirmed reservation, after the stay has ended
* Rate limiting on login and registration (10 requests per minute per IP, shared)
* Request validation and consistent error responses for application errors

## Demo data
The dev profile fills an empty database with sample users, properties, reservations and reviews (described in `DataSeeder.java`). All demo accounts use the password `haslo123`.

| Email | Role |
|---|---|
| jan@example.com | HOST |
| marek@example.com | HOST |
| anna@example.com | GUEST |
| piotr@example.com | GUEST |

## Roles and permissions
| Action | Not logged in | GUEST | HOST |
|---|:---:|:---:|:---:|
| Register and log in | ✅ | ✅ | ✅ |
| Search properties and read reviews | ✅ | ✅ | ✅ |
| View own profile | ❌ | ✅ | ✅ |
| View properties of a given user | ❌ | ✅ | ✅ |
| Make a reservation | ❌ | ✅ | ✅ |
| View own reservations | ❌ | ✅ | ✅ |
| Cancel a reservation (own booking) | ❌ | ✅ | ✅ |
| Review a stay (own booking) | ❌ | ✅ | ✅ |
| Add a property | ❌ | ❌ | ✅ |
| Edit or delete own property | ❌ | ❌ | ✅ |
| View reservations for own properties | ❌ | ❌ | ✅ |
| Confirm a reservation for own property | ❌ | ❌ | ✅ |
| Cancel a reservation for own property | ❌ | ❌ | ✅ |
