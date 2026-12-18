
# Roles and Authentication — Explanation

## Purpose

The security architecture defines authentication,
authorization, and access control for the Finance Bank
application.

It uses the built-in WildFly Elytron security framework
without implementing a custom authentication system.

## Components

| Component | Responsibility |
|---|---|
| Swing Client | Accepts user credentials and sends authenticated SOAP requests. |
| HTTP Basic Authentication | Transfers credentials with HTTP requests. |
| HTTPS | Protects communication between the client and server. |
| WildFly Elytron | Authenticates users and provides the Security Context. |
| JDBC Realm | Retrieves password hashes and roles from H2. |
| BCrypt | Provides secure password hashing. |
| Person | Stores usernames and password hashes. |
| PersonRole | Stores assigned security roles. |
| Roles | Defines the supported role constants. |
| CurrentUserService | Identifies the authenticated user and customer. |
| @RolesAllowed | Restricts access to protected service methods. |

### Roles

| Role | Responsibility |
|---|---|
| EMPLOYEE | Manages customers and performs banking operations. |
| CUSTOMER | Accesses and manages their own stock portfolio. |

The role names are defined in a Java constants class:

```text
public final class Roles {
    public static final String EMPLOYEE = "EMPLOYEE";
    public static final String CUSTOMER = "CUSTOMER";
}
```

### Authorization Matrix

| Operation | EMPLOYEE | CUSTOMER |
|---|:---:|:---:|
| createCustomer | Yes | No |
| findCustomerByNumber | Yes | No |
| findCustomersByName | Yes | No |
| getBankVolume | Yes | No |
| getDepotStatus | Yes | No |
| getMyDepotStatus | No | Yes |
| searchStock | Yes | Yes |
| quoteStock | Yes | Yes |
| getStockHistory | Yes | Yes |
| buyStock | Yes | No |
| sellStock | Yes | No |
| buyStockForMe | No | Yes |
| sellStockForMe | No | Yes |

Permissions are combined if a person has both roles.

### SOAP Client Authentication

The proposed client implementation uses BindingProvider
to configure credentials for SOAP requests.

```text
BindingProvider bp = (BindingProvider) port;

bp.getRequestContext().put(
    BindingProvider.USERNAME_PROPERTY, username);

bp.getRequestContext().put(
    BindingProvider.PASSWORD_PROPERTY, password);
```

Credentials remain in client memory until logout.

### Current User Identification

CurrentUserService retrieves the authenticated username
from the EJB Security Context.

```text
sessionContext.getCallerPrincipal().getName();
```

For personal customer operations, the customerId is
resolved on the server through CustomerRepository.

The client cannot select another customer's ID
when using ForMe operations.

## Design Decisions

| Decision | Reason |
|---|---|
| Two security roles | Covers the project requirements with minimal complexity. |
| WildFly Elytron | Reuses the built-in security framework. |
| JDBC Realm | Uses existing database entities for authentication. |
| BCrypt | Protects stored passwords against offline password cracking. |
| HTTP Basic Authentication | Simplifies client authentication without token management. |
| HTTPS | Protects credentials during transmission. |
| @RolesAllowed | Provides declarative role-based access control. |
| CurrentUserService | Prevents unauthorized access to other customer portfolios. |
| Manual creation of the first employee | Avoids an additional administration interface. |
| Automatic CUSTOMER role assignment | Simplifies customer creation. |

The first employee is created manually in the database
with the EMPLOYEE role and a password hash.

New customers are created by employees through
CustomerService and receive the CUSTOMER role.

## Constraints

- HTTP Basic Authentication must only be used over HTTPS.
- Server certificate and hostname verification are mandatory.
- Passwords must be stored as BCrypt hashes.
- Plaintext passwords and Authorization headers must
  never be written to logs or files.
- Protection against brute-force authentication attempts
  is required.
- Client credentials and SOAP proxies must be released
  during logout.
- No JWT or custom session management.
- No additional ADMIN role.
- No separate AuthenticationService unless required.
- Internal services and repositories must not be exposed
  as SOAP endpoints.
- Authorization must be enforced on the server.
- Customer operations must be restricted to the
  authenticated customer's own portfolio.

The security architecture represents the target design.
Its configuration and implementation must be verified.

## References

- [Roles and Authentication](../05-roles-authentication.md)
- [JPA Class Diagram](../02-jpa-class-diagram.md)
- [Services and Repositories](../04-services-repositories.md)
- [Open Issues](../OPEN_ISSUES.md)
