
# Roles and Authentication

## Authentication and Authorization

```mermaid
sequenceDiagram
    actor U as User
    participant C as Swing Client
    participant W as WildFly / Elytron
    participant D as H2 Database
    participant S as SOAP / EJB Service

    U->>C: Username and Password
    Note over C: Credentials stored in memory only
    C->>W: SOAP Request + HTTP Basic (HTTPS)
    W->>D: Retrieve user and roles
    D-->>W: PasswordHash + Roles
    Note over W: Verify password and load roles

    alt Invalid credentials
        W-->>C: HTTP 401 Unauthorized
    else Authenticated
        W->>S: Invocation with Security Context
        alt Required role granted
            Note over S: @RolesAllowed
            S-->>C: SOAP Response
        else Required role missing
            S-->>C: Access denied
        end
    end

    U->>C: Logout
    Note over C: Release credentials and SOAP proxy
```

## Roles and Data Model

```mermaid
classDiagram
direction TB

class Person {
    +Long personId
    +String username
    -String passwordHash
}
class PersonRole {
    -PersonRoleId id
    -Person person
}
class PersonRoleId {
    -Long personId
    -String role
}
class Customer {
    -Long customerId
    -Person person
}
class Employee {
    -Long personId
    -Person person
}
class Roles {
    <<constants>>
    +String EMPLOYEE$
    +String CUSTOMER$
}
class Elytron {
    <<WildFly>>
}
class CurrentUserService {
    +getCurrentUsername() String
    +getCurrentCustomerId() Long
}

Person "1" -- "0..*" PersonRole
PersonRole *-- PersonRoleId
Person "1" -- "0..1" Customer
Person "1" -- "0..1" Employee
PersonRoleId ..> Roles : permitted values
Elytron ..> Person : JDBC
Elytron ..> PersonRole : JDBC
CurrentUserService ..> Elytron : Security Context
CurrentUserService ..> Customer : via CustomerRepository
```

[Explanation](explanations/05-roles-authentication.md)
