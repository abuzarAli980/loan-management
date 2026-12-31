# Keycloak Integration Guide
## A Practical Guide for Backend Authentication and Authorization

### 1. Introduction

Keycloak is an open-source Identity and Access Management (IAM) solution. It provides centralized authentication and authorization for applications.

Instead of implementing password verification, token generation, session management, and user authentication independently, an application can delegate these responsibilities to Keycloak.

This guide explains how to integrate Keycloak into an application with:
- Multiple user roles.
- Branch-based or department-based access.
- A relational database such as PostgreSQL, MySQL, Oracle, or DB2.
- Separate backend services, such as a Core API and Data Access service.

### 2. Understanding the Architecture

A typical architecture looks like this:

**Frontend → Core API → Data Access Service → Database**

Keycloak operates as the identity provider.

Responsibilities:

| Component | Responsibility |
|---|---|
| Keycloak | User authentication, password management, token generation |
| Frontend | Collect credentials and securely manage authentication flow |
| Core API | Validate tokens, enforce roles and application permissions |
| Data Access Service | Execute database operations |
| Database | Store application-specific user information and business data |

The frontend communicates with the Core API. The Core API validates the user's identity and permissions before forwarding authorized requests to the Data Access service.

### 3. Setting Up Keycloak

**Step 1: Install Keycloak**

Keycloak can be installed using Docker or its standalone distribution.

For development, Docker is convenient:

`docker run -p 8080:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:latest start-dev`

For production, use a supported production configuration, persistent storage, secure administrative credentials, and HTTPS.

**Step 2: Create an Admin Account**

Open the Keycloak administration console and sign in using your administrator credentials.

**Step 3: Create a Realm**

A realm is an isolated space for managing users, roles, clients, and authentication settings.

For example:

`company-realm`

Use a separate realm for each application or security boundary where appropriate.

**Step 4: Create a Client**

A client represents an application or service that communicates with Keycloak.

For a backend application, configure an appropriate OpenID Connect client.

Typical settings include:
- Client authentication enabled for confidential backend clients.
- Standard Flow enabled when using Authorization Code Flow.
- Redirect URIs configured for the actual frontend.
- Direct Access Grants disabled for production browser-based login.

Never expose a confidential client secret in frontend code.

### 4. Creating Application Roles

Create roles according to the application's business requirements.

For example:

| Role | Permissions |
|---|---|
| BRANCH_USER | Access own branch's dashboard and operations |
| HELPDESK_USER | Access helpdesk operations and permitted cross-branch reports |

Assign these roles to the relevant Keycloak users.

The backend must enforce permissions. Hiding a frontend screen is not sufficient security.

### 5. Creating Users

Create test users in the realm.

For example:

- `branch_user_1`
- `helpdesk_user_1`

Assign each user the appropriate role.

Configure passwords and required user actions.

For development, users can be created manually through the Keycloak console. In production, use an approved user provisioning process.

### 6. Connecting Keycloak Users to the Application Database

Keycloak manages authentication, but applications often need additional business information.

For example, the application database might contain:

**USERS table**
- USER_ID
- NAME
- ROLE_ID
- BRANCH_ID
- KEYCLOAK_USER_ID

The `KEYCLOAK_USER_ID` column stores the unique `sub` claim from the Keycloak token.

Example:

| USER_ID | NAME | ROLE_ID | BRANCH_ID | KEYCLOAK_USER_ID |
|---|---|---|---|---|
| 1 | User A | 1 | 10 | Keycloak UUID A |
| 2 | User B | 2 | NULL | Keycloak UUID B |

Create a unique constraint or index on the Keycloak user identifier, allowing multiple unlinked records to remain NULL if required by the database.

**Why is this mapping necessary?**

Keycloak knows who authenticated, but it does not automatically know the application's branch assignment, internal database ID, or business-specific permissions.

The `sub` claim provides the link between the Keycloak identity and the application's user record.

### 7. Understanding the Authentication Flow

The recommended flow is:

1. The user enters credentials in the frontend.
2. The frontend initiates an OpenID Connect Authorization Code Flow with PKCE.
3. Keycloak authenticates the user.
4. Keycloak issues an access token.
5. The frontend sends the access token to the Core API using the Bearer authorization scheme.
6. The Core API validates the token.
7. The Core API extracts the user's `sub` and role claims.
8. The Core API retrieves the corresponding application user record from the database through the Data Access service.
9. The application uses the trusted database record to enforce business-level authorization.

### 8. Configuring JWT Validation in Quarkus

Add the Quarkus OIDC extension to the Core API project.

Example Maven dependency:

`quarkus-oidc`

Configure the following in `application.properties`:

```properties
quarkus.oidc.auth-server-url=https://keycloak.example.com/realms/company-realm
quarkus.oidc.application-type=service
```

The backend can now validate incoming access tokens against the configured Keycloak realm.

Protect resource methods:

```java
@Authenticated
@Path("/api")
public class MainResource {
}
```

For role-based access:

```java
@GET
@Path("/branch-dashboard")
@RolesAllowed("BRANCH_USER")
public Response getBranchDashboard() {
    return Response.ok().build();
}
```

For endpoints accessible by multiple roles:

```java
@GET
@Path("/reports")
@RolesAllowed({"BRANCH_USER", "HELPDESK_USER"})
public Response getReports() {
    return Response.ok().build();
}
```

### 9. Implementing Branch-Level Authorization

Role-based authorization alone is not sufficient when users have access to different branches.

For example, two users may both have the `BRANCH_USER` role but belong to different branches.

A secure implementation should:

1. Extract the Keycloak `sub` from the validated token.
2. Retrieve the corresponding user from the application database.
3. Obtain the user's trusted `BRANCH_ID` or `BRANCH_CODE`.
4. Ignore any branch identifier submitted by a branch user.
5. Apply the authenticated user's branch to the database query.

Example:

```java
String keycloakUserId = jwt.getSubject();

AuthenticatedUserDTO user =
    mainService.getAuthenticatedUser(keycloakUserId);

if (user == null || user.getBRANCH_ID() == null) {
    throw new ForbiddenException("Branch not assigned");
}

request.setBRANCH_ID(user.getBRANCH_ID());
```

For helpdesk users, cross-branch access can be permitted where required by business rules.

**Important:** Never trust a user-submitted `USER_ID`, `BRANCH_ID`, `BRANCH_CODE`, or `CREATED_BY` when these values should come from the authenticated identity.

### 10. Protecting Communication Between Backend Services

If the application has a Core API and a separate Data Access service, the Data Access service should not be freely accessible.

One development approach is an internal API key.

For example, configure an environment variable:

`INTERNAL_API_KEY=your-random-secret`

Reference it in both services:

```properties
app.internal-api-key=${INTERNAL_API_KEY}
```

The Core API automatically attaches a custom header to its Data Access requests:

```http
X-Internal-API-Key: your-random-secret
```

The Data Access service implements a request filter that checks the header and rejects requests with missing or incorrect keys.

Additional production protections should include:
- Private networking and firewall restrictions.
- TLS for service-to-service communication.
- Secure secret storage and rotation.
- Least-privilege service identities.

An API key is an additional service authentication mechanism, not a replacement for user authentication.

### 11. Password Management

When Keycloak is responsible for authentication, it should also be responsible for password management.

Recommended practices:

- Never store plaintext passwords in the application database.
- Use Keycloak's password hashing and credential management.
- Configure password policies appropriate to the organization.
- Require secure password reset and account recovery processes.
- Disable legacy password verification in the application once migration is complete.

Passwords should be stored using secure one-way password hashing, not reversible encryption.

### 12. Token Expiration and Refresh

Keycloak access tokens have a limited lifetime.

The application should:
- Validate token signatures and expiration.
- Reject expired or invalid tokens.
- Use the appropriate refresh flow when a new access token is needed.
- Protect refresh tokens and never expose them unnecessarily.
- Handle logout and session termination appropriately.

For browser applications, use Authorization Code Flow with PKCE and an appropriate secure token-handling strategy.

### 13. Testing with Insomnia

Before integrating the frontend, test the backend independently.

**Test 1: Obtain a token**

Use the appropriate Keycloak token endpoint and configured development flow.

**Test 2: Access a protected endpoint**

Send:

```http
Authorization: Bearer ACCESS_TOKEN
```

Expected: successful response for an authorized user.

**Test 3: Invalid or expired token**

Expected: `401 Unauthorized`.

**Test 4: Incorrect role**

Expected: `403 Forbidden`.

**Test 5: Branch isolation**

Authenticate as a branch user assigned to branch A, then submit branch B in the request.

Expected: the backend still restricts the request to branch A.

**Test 6: Helpdesk access**

Authenticate as a helpdesk user.

Expected: access to the permitted helpdesk operations and cross-branch reports.

**Test 7: Internal API key**

Call the Data Access service directly with:
- No API key.
- Incorrect API key.
- Correct API key.

Expected: reject the first two and accept the third.

### 14. Common HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 400 | Invalid request |
| 401 | Missing, invalid, or expired authentication |
| 403 | Authenticated but insufficient permissions |
| 404 | Requested resource not found |
| 500 | Internal server error |

### 15. Recommended Implementation Order

1. Install and configure Keycloak.
2. Create a realm and client.
3. Create application roles.
4. Create test users.
5. Add the Keycloak user identifier to the application database.
6. Configure OIDC/JWT validation in the Core API.
7. Implement role-based authorization.
8. Implement database user mapping.
9. Implement branch-level authorization.
10. Secure Core API-to-Data Access communication.
11. Implement logging and security monitoring.
12. Test all authentication and authorization scenarios.
13. Integrate the frontend only after backend security is verified.

### Conclusion

Keycloak should act as the centralized identity provider, while the Core API remains responsible for enforcing application-specific authorization.

This separation makes the system easier to maintain, more secure, and more scalable.

The most important principle is:

**Keycloak authenticates the user. The application backend determines what that authenticated user is allowed to do.**